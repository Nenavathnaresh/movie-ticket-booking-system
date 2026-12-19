
package com.moviebooking.persistence.entity;

import com.moviebooking.domain.enums.ShowSeatStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "show_seats",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_show_seat",
                        columnNames = {"show_id", "seat_id"}
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ShowSeatEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal price;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "show_id", nullable = false)
    private ShowEntity show;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "seat_id", nullable = false)
    private SeatEntity seat;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ShowSeatStatus status;

    @Column(name = "locked_by")
    private UUID lockedBy;

    @Column(name = "booked_by")
    private UUID bookedBy;

    @Column(name = "lock_expiry_time")
    private LocalDateTime lockExpiryTime;

    public ShowSeatEntity(
            ShowEntity show,
            SeatEntity seat,
            BigDecimal price
    ) {
        if (show == null) {
            throw new IllegalArgumentException(
                    "ShowSeat show cannot be null"
            );
        }

        if (seat == null) {
            throw new IllegalArgumentException(
                    "ShowSeat seat cannot be null"
            );
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "ShowSeat price must be greater than zero"
            );
        }

        if (!seat.getScreen().getId().equals(show.getScreen().getId())) {
            throw new IllegalArgumentException(
                    "Seat must belong to the screen associated with the show"
            );
        }

        this.show = show;
        this.seat = seat;
        this.price = price;
        this.status = ShowSeatStatus.AVAILABLE;
        this.lockedBy = null;
        this.bookedBy = null;
        this.lockExpiryTime = null;
    }


    public boolean lock(
            UUID userId,
            LocalDateTime now,
            long lockDurationInMinutes
    ) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (now == null) {
            throw new IllegalArgumentException("Current time cannot be null");
        }

        if (lockDurationInMinutes <= 0) {
            throw new IllegalArgumentException(
                    "Lock duration must be greater than zero"
            );
        }

        if (status == ShowSeatStatus.BOOKED) {
            return false;
        }

        if (status == ShowSeatStatus.LOCKED) {

            if (lockExpiryTime == null) {
                return false;
            }

            if (lockExpiryTime.isAfter(now)) {
                return false;
            }
        }

        this.status = ShowSeatStatus.LOCKED;
        this.lockedBy = userId;
        this.bookedBy = null;
        this.lockExpiryTime = now.plusMinutes(lockDurationInMinutes);

        return true;
    }

    public boolean unlock(UUID userId, LocalDateTime now) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (now == null) {
            throw new IllegalArgumentException("Current time cannot be null");
        }

        if (status != ShowSeatStatus.LOCKED) {
            return false;
        }

        if (!userId.equals(lockedBy)) {
            return false;
        }

        if (lockExpiryTime == null || !lockExpiryTime.isAfter(now)) {
            return false;
        }

        this.status = ShowSeatStatus.AVAILABLE;
        this.lockedBy = null;
        this.lockExpiryTime = null;

        return true;
    }

    public boolean confirmBooking(UUID userId, LocalDateTime now) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (now == null) {
            throw new IllegalArgumentException("Current time cannot be null");
        }

        if (status != ShowSeatStatus.LOCKED) {
            return false;
        }

        if (!userId.equals(lockedBy)) {
            return false;
        }

        if (lockExpiryTime == null || !lockExpiryTime.isAfter(now)) {
            return false;
        }

        this.status = ShowSeatStatus.BOOKED;
        this.bookedBy = userId;
        this.lockedBy = null;
        this.lockExpiryTime = null;

        return true;
    }

    public boolean releaseBooking(UUID userId) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (status != ShowSeatStatus.BOOKED) {
            return false;
        }

        if (!userId.equals(bookedBy)) {
            return false;
        }

        this.status = ShowSeatStatus.AVAILABLE;
        this.bookedBy = null;

        return true;
    }

    public boolean releaseExpiredLock(LocalDateTime now) {
        if (now == null) {
            throw new IllegalArgumentException("Current time cannot be null");
        }

        if (status != ShowSeatStatus.LOCKED) {
            return false;
        }

        if (lockExpiryTime == null || lockExpiryTime.isAfter(now)) {
            return false;
        }

        this.status = ShowSeatStatus.AVAILABLE;
        this.lockedBy = null;
        this.lockExpiryTime = null;

        return true;
    }

}
