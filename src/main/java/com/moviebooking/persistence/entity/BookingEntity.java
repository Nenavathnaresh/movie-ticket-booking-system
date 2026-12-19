package com.moviebooking.persistence.entity;

import com.moviebooking.domain.enums.BookingStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.AccessLevel;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.*;

@Entity
@Table(name = "bookings")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class BookingEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "show_id", nullable = false)
    private ShowEntity show;

    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "booking_show_seats",
            joinColumns = @JoinColumn(name = "booking_id"),
            inverseJoinColumns = @JoinColumn(name = "show_seat_id"),
            uniqueConstraints = @UniqueConstraint(
                    name = "uk_booking_show_seat",
                    columnNames = {"booking_id", "show_seat_id"}
            )
    )
    @OrderColumn(name = "seat_order")
    private List<ShowSeatEntity> showSeats = new ArrayList<>();

    @Column(name = "total_amount", nullable = false, precision = 10, scale = 2)
    private BigDecimal totalAmount;

    @Column(name = "booking_time", nullable = false)
    private LocalDateTime bookingTime;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private BookingStatus status;

    public BookingEntity(
            UserEntity user,
            ShowEntity show,
            List<ShowSeatEntity> showSeats
    ) {

        if (user == null) {
            throw new IllegalArgumentException("Booking user can not be null");
        }

        if (show == null) {
            throw new IllegalArgumentException("Booking show can not be null");
        }

        if (showSeats == null || showSeats.isEmpty()) {
            throw new IllegalArgumentException(
                    "Booking showSeats can not be null or empty"
            );
        }

        if (showSeats.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException(
                    "ShowSeats cannot contain null values"
            );
        }

        Set<UUID> seatIds = new HashSet<>();

        for (ShowSeatEntity showSeat : showSeats) {

            if (showSeat.getId() == null ||
                    !seatIds.add(showSeat.getId())) {
                throw new IllegalArgumentException(
                        "Invalid or duplicate show seats"
                );
            }

            if (showSeat.getShow() == null ||
                    !Objects.equals(show.getId(), showSeat.getShow().getId())) {
                throw new IllegalArgumentException(
                        "All ShowSeats must belong to the same Show"
                );
            }
        }

        this.user = user;
        this.show = show;
        this.showSeats = new ArrayList<>(showSeats);

        this.totalAmount = showSeats.stream()
                .map(ShowSeatEntity::getPrice)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        this.bookingTime = LocalDateTime.now();
        this.status = BookingStatus.PENDING;
    }

    public void confirmBooking() {
        if (status != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending bookings can be confirmed"
            );
        }

        status = BookingStatus.CONFIRMED;
    }

    public void cancelBooking() {
        if (status == BookingStatus.CANCELLED ||
                status == BookingStatus.FAILED) {
            throw new IllegalStateException(
                    "Booking cannot be cancelled in its current state"
            );
        }

        status = BookingStatus.CANCELLED;
    }

    public void failBooking() {
        if (status != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending bookings can be failed"
            );
        }

        status = BookingStatus.FAILED;
    }

    public List<ShowSeatEntity> getShowSeats() {
        return Collections.unmodifiableList(showSeats);
    }
}