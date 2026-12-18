
package com.moviebooking.service;

import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.enums.PaymentStatus;
import com.moviebooking.domain.enums.ShowSeatStatus;
import com.moviebooking.domain.model.*;
import com.moviebooking.repository.BookingRepository;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class BookingService {
    private final BookingRepository bookingRepository;
    private final TicketService ticketService;

    public BookingService(BookingRepository bookingRepository, TicketService ticketService) {
        if (bookingRepository == null){
            throw new IllegalArgumentException("Booking repository can't be null");
        }
        if (ticketService == null) {
            throw new IllegalArgumentException(
                    "Ticket service can't be null");
        }

        this.bookingRepository = bookingRepository;
        this.ticketService = ticketService;
    }

    public Booking createBooking(User user, Show show, List<ShowSeat> selectedSeats ) {
        // Implementation
        if (user == null){
            throw new IllegalArgumentException("User can not be null");
        }
        if (show == null){
            throw new IllegalArgumentException("Show can not be null");
        }
        if (selectedSeats == null || selectedSeats.isEmpty()){
            throw new IllegalArgumentException("Selected seats can not be null or empty");
        }
        if (selectedSeats.stream().anyMatch(Objects::isNull)){
            throw new IllegalArgumentException("Selected seats cannot contain null elements");
        }
        Set<UUID> seatIds = new HashSet<>();

        for (ShowSeat showSeat : selectedSeats) {
            if (!seatIds.add(showSeat.getId())) {
                throw new IllegalArgumentException("Duplicate seats are not allowed");
            }
        }
        if (selectedSeats.stream()
                .anyMatch(showSeat -> !show.getId().equals(showSeat.getShow().getId()))) {
            throw new IllegalArgumentException(
                    "All selected seats must belong to the requested show"
            );
        }
        UUID userId = user.getId();
        LocalDateTime now = LocalDateTime.now();
        long lockDurationInMinutes = 5;
        List<ShowSeat> lockedSeats = new ArrayList<>();

        for (ShowSeat showSeat : selectedSeats) {
            boolean locked = showSeat.lock( userId, now, lockDurationInMinutes );

            if (!locked) {
                LocalDateTime rollbackTime = LocalDateTime.now();

                for (ShowSeat lockedSeat : lockedSeats) {
                    lockedSeat.unlock(userId, rollbackTime);
                }
                throw new IllegalStateException( "One or more selected seats are unavailable" );
            }

            lockedSeats.add(showSeat);
        }

        try {
            Booking booking = new Booking(user, show, selectedSeats);
            bookingRepository.save(booking);
            return booking;
        }catch (RuntimeException exception){
            for (ShowSeat lockedSeat:lockedSeats){
                lockedSeat.unlock(userId,now);
            }
            throw  exception;
        }

    }

    public void confirmBooking(Booking booking, Payment payment, String transactionId) {

        // 1. Validate booking and payment
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("Booking status should be PENDING");
        }

        if (payment.getPaymentStatus() != PaymentStatus.INITIATED) {
            throw new IllegalStateException("Payment status should be INITIATED");
        }

        if (!booking.getId().equals(payment.getBooking().getId())) {
            throw new IllegalArgumentException( "Payment does not belong to this booking" );
        }

        // 2. Record successful payment
        payment.markSuccessful(transactionId);

        // 3. Validate all seats
        UUID userId = booking.getUser().getId();
        LocalDateTime now = LocalDateTime.now();

        boolean hasInvalidSeat = booking.getShowSeats().stream()
                .anyMatch(showSeat ->
                        showSeat.getStatus() != ShowSeatStatus.LOCKED
                                || !Objects.equals(showSeat.getLockedBy(), userId)
                                || showSeat.getLockExpiryTime() == null
                                || !showSeat.getLockExpiryTime().isAfter(now)
                );

        // 4. If any seat is invalid, refund and fail booking
        if (hasInvalidSeat) {

            for (ShowSeat showSeat : booking.getShowSeats()) {
                if (showSeat.getStatus() == ShowSeatStatus.LOCKED
                        && Objects.equals(showSeat.getLockedBy(), userId)) {
                    showSeat.unlock(userId, now);
                }
            }

            payment.refund();
            booking.failBooking();
            return ;
        }

        // 5. Confirm all seats
        List<ShowSeat> confirmedSeats = new ArrayList<>();
        for (ShowSeat showSeat : booking.getShowSeats()) {
            boolean confirmed = showSeat.confirmBooking(userId, now);

            if (!confirmed) {

                // Release only seats confirmed during this attempt
                for (ShowSeat confirmedSeat : confirmedSeats) {
                    confirmedSeat.releaseBooking(userId);
                }

                // Unlock remaining seats belonging to this booking
                for (ShowSeat remainingSeat : booking.getShowSeats()) {
                    if (remainingSeat.getStatus() == ShowSeatStatus.LOCKED
                            && Objects.equals(remainingSeat.getLockedBy(), userId)) {
                        remainingSeat.unlock(userId, now);
                    }
                }

                payment.refund();
                booking.failBooking();
                return;
            }

            // Track only successfully confirmed seats
            confirmedSeats.add(showSeat);
        }

        // 6. Confirm booking
        booking.confirmBooking();

        // 7. Generate e-ticket after successful confirmation
        ticketService.generateTicket(booking);
    }

    public void cancelBooking(Booking booking, Payment payment) {

        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        if (booking.getStatus() == BookingStatus.PENDING) {
            UUID userId = booking.getUser().getId();
            LocalDateTime now = LocalDateTime.now();
            boolean invalidSeat = booking.getShowSeats().stream()
                    .anyMatch(showSeat ->
                            showSeat.getStatus() != ShowSeatStatus.LOCKED
                                    || !Objects.equals(showSeat.getLockedBy(), userId)
                                    || showSeat.getLockExpiryTime() == null
                                    || !showSeat.getLockExpiryTime().isAfter(now)
                    );
            if (invalidSeat){
                throw new IllegalStateException("Not valid seat");
            }
            for (var showSeat : booking.getShowSeats()) {
                showSeat.unlock(userId,now);
            }
            booking.cancelBooking();
            return;
        }

        if (booking.getStatus() == BookingStatus.CONFIRMED) {

            if (payment == null) {
                throw new IllegalArgumentException(  "Payment cannot be null for a confirmed booking" );
            }

            if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
                throw new IllegalStateException( "Only successful payments can be refunded" );
            }
            UUID userId = booking.getUser().getId();
            if (!booking.getId().equals(payment.getBooking().getId())) {
                throw new IllegalArgumentException("Payment does not belong to this booking" );
            }
            boolean hasInvalidSeat = booking.getShowSeats().stream()
                    .anyMatch(showSeat ->
                            showSeat.getStatus() != ShowSeatStatus.BOOKED
                                    || !Objects.equals(
                                    showSeat.getBookedBy(),
                                    userId
                            )
                    );

            if (hasInvalidSeat) {
                throw new IllegalStateException("One or more seats cannot be released");
            }
            payment.refund();

            for (var showSeat : booking.getShowSeats()) {
                showSeat.releaseBooking(userId);
            }

            booking.cancelBooking();
            ticketService.cancelTicketForBooking(booking);
            return;
        }

        throw new IllegalStateException("Booking cannot be cancelled in its current state: " + booking.getStatus() );
    }

    public void handlePaymentFailure(Booking booking, Payment payment) {

        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        if (payment == null) {
            throw new IllegalArgumentException("Payment cannot be null");
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException("Booking must be PENDING");
        }

        if (payment.getPaymentStatus() != PaymentStatus.INITIATED) {
            throw new IllegalStateException("Payment must be INITIATED");
        }

        if (!payment.getBooking().getId().equals(booking.getId())) {
            throw new IllegalArgumentException("Payment does not belong to this booking");
        }

        // 1. Mark payment as failed
        payment.markFailed();

        // 2. Get booking user's ID
        UUID userId = booking.getUser().getId();
        LocalDateTime now = LocalDateTime.now();

        // 3. Release all seats locked by this user
        for (ShowSeat showSeat : booking.getShowSeats()) {
            if (showSeat.getStatus() == ShowSeatStatus.LOCKED
                    && Objects.equals(showSeat.getLockedBy(), userId)) {
                showSeat.unlock(userId, now);
            }
        }

        // 4. Mark booking as failed
        booking.failBooking();
    }


}
