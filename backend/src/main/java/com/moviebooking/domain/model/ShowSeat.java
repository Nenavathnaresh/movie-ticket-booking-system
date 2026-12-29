package com.moviebooking.domain.model;

import com.moviebooking.domain.enums.ShowSeatStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class ShowSeat {
    private final UUID id;
    private final BigDecimal price;
    private final Show show;
    private final Seat seat;
    private ShowSeatStatus status;
    private UUID lockedBy;
    private UUID bookedBy;
    private LocalDateTime lockExpiryTime;

    public ShowSeat(Show show, Seat seat, BigDecimal price) {
        if (show == null){
            throw new IllegalArgumentException("ShowSeat show can not be null");
        }

        if (seat == null){
            throw new IllegalArgumentException("ShowSeat seat can not be null");
        }

        if (price == null || price.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("ShowSeat price must be greater than zero");
        }

        if (!seat.getScreen().getId().equals(show.getScreen().getId())) {
            throw new IllegalArgumentException("Seat must belong to the screen associated with the show" );
        }

        this.id = UUID.randomUUID();
        this.price = price;
        this.show = show;
        this.seat = seat;
        this.status = ShowSeatStatus.AVAILABLE;
        this.lockedBy = null;
        this.bookedBy = null;
        this.lockExpiryTime = null;

    }

    public synchronized boolean lock(  UUID userId, LocalDateTime now, long lockDurationInMinutes  ) {
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (now == null) {
            throw new IllegalArgumentException("Current time cannot be null");
        }

        if (lockDurationInMinutes <= 0) {
            throw new IllegalArgumentException("Lock duration must be greater than zero" );
        }

        if (status == ShowSeatStatus.BOOKED) {
            return false;
        }

        if (status == ShowSeatStatus.LOCKED
                && lockExpiryTime != null
                && lockExpiryTime.isAfter(now)) {
            return false;
        }

        this.status = ShowSeatStatus.LOCKED;
        this.lockedBy = userId;
        this.lockExpiryTime = now.plusMinutes(lockDurationInMinutes);

        return true;
    }

    public synchronized boolean unlock(UUID userId, LocalDateTime now){
        if (userId == null) {
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (now == null) {
            throw new IllegalArgumentException("Current time cannot be null");
        }

        if (status != ShowSeatStatus.LOCKED ) {
            return false;
        }
        if (!userId.equals(lockedBy)) {
            return false;
        }

        if (!lockExpiryTime.isAfter(now)) {
            return false;
        }
        this.status = ShowSeatStatus.AVAILABLE;
        this.lockedBy = null;
        this.lockExpiryTime = null;
        return true;
    }

    public synchronized boolean confirmBooking(UUID userId, LocalDateTime now ){
        if (userId == null){
            throw new IllegalArgumentException("User ID cannot be null");
        }
        if (now == null){
            throw new IllegalArgumentException("Current time cannot be null");
        }

        if (status != ShowSeatStatus.LOCKED) {
            return false;
        }
        if (!userId.equals(lockedBy)) {
            return false;
        }
        if (!lockExpiryTime.isAfter(now)) {
            return false;
        }
        this.status = ShowSeatStatus.BOOKED;
        this.bookedBy = userId;
        this.lockedBy = null;
        this.lockExpiryTime = null;

        return true;
    }

    public synchronized boolean releaseBooking(UUID userId) {
        if (userId == null){
            throw new IllegalArgumentException("User ID cannot be null");
        }

        if (status != ShowSeatStatus.BOOKED) {
            return false;
        }

        if (!userId.equals(bookedBy)){
            return false;
        }

        this.status = ShowSeatStatus.AVAILABLE;
        this.bookedBy = null;
        return true;
    }

    public synchronized boolean releaseExpiredLock(LocalDateTime now) {

        if (now == null) {
            throw new IllegalArgumentException("Current time cannot be null");
        }

        if (status != ShowSeatStatus.LOCKED) {
            return false;
        }

        if (lockExpiryTime.isAfter(now)) {
            return false;
        }

        this.status = ShowSeatStatus.AVAILABLE;
        this.lockedBy = null;
        this.lockExpiryTime = null;

        return true;
    }

    public UUID getId() {
        return id;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public Show getShow() {
        return show;
    }

    public Seat getSeat() {
        return seat;
    }

    public ShowSeatStatus getStatus() {
        return status;
    }

    public UUID getLockedBy() {
        return lockedBy;
    }
    public UUID getBookedBy() {
        return bookedBy;
    }

    public LocalDateTime getLockExpiryTime() {
        return lockExpiryTime;
    }
}
