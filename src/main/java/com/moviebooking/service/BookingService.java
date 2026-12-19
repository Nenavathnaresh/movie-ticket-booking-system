
package com.moviebooking.service;

import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.enums.PaymentStatus;
import com.moviebooking.domain.enums.ShowSeatStatus;
import com.moviebooking.domain.model.*;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.*;
import com.moviebooking.persistence.repository.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
public class BookingService {
    private final TicketService ticketService;
    private final BookingJpaRepository bookingJpaRepository;
    private final UserJpaRepository userJpaRepository;
    private final ShowJpaRepository showJpaRepository;
    private final ShowSeatJpaRepository showSeatJpaRepository;
    private final PaymentJpaRepository paymentJpaRepository;

    public BookingService(
            TicketService ticketService,
            BookingJpaRepository bookingJpaRepository,
            UserJpaRepository userJpaRepository,
            ShowJpaRepository showJpaRepository,
            ShowSeatJpaRepository showSeatJpaRepository,
            PaymentJpaRepository paymentJpaRepository
    ) {
        this.ticketService = Objects.requireNonNull(ticketService);
        this.bookingJpaRepository = Objects.requireNonNull(bookingJpaRepository);
        this.userJpaRepository = Objects.requireNonNull(userJpaRepository);
        this.showJpaRepository = Objects.requireNonNull(showJpaRepository);
        this.showSeatJpaRepository = Objects.requireNonNull(showSeatJpaRepository);
        this.paymentJpaRepository = Objects.requireNonNull(paymentJpaRepository);
    }

    @Transactional
    public BookingEntity createBooking(
            UUID userId,
            UUID showId,
            List<UUID> showSeatIds
    ) {
        if (userId == null || showId == null) {
            throw new IllegalArgumentException(
                    "User ID and Show ID are required"
            );
        }

        if (showSeatIds == null || showSeatIds.isEmpty()) {
            throw new IllegalArgumentException(
                    "At least one seat must be selected"
            );
        }

        if (showSeatIds.stream().anyMatch(Objects::isNull)) {
            throw new IllegalArgumentException(
                    "Seat IDs cannot contain null values"
            );
        }

        if (new HashSet<>(showSeatIds).size() != showSeatIds.size()) {
            throw new IllegalArgumentException(
                    "Duplicate seats are not allowed"
            );
        }

        UserEntity user = userJpaRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found") );

        ShowEntity show = showJpaRepository.findById(showId)
                .orElseThrow(() ->
                        new ResourceNotFoundException("Show not found")
                );

        // Acquire database locks in a consistent order.
        List<UUID> sortedSeatIds = showSeatIds.stream()
                .sorted()
                .toList();

        Map<UUID, ShowSeatEntity> selectedSeatsMap = new HashMap<>();

// First, acquire all database row locks.
        for (UUID seatId : sortedSeatIds) {

            ShowSeatEntity showSeat = showSeatJpaRepository
                    .findByIdForUpdate(seatId)
                    .orElseThrow(() ->
                            new ResourceNotFoundException(
                                    "Show seat not found: " + seatId
                            )
                    );

            selectedSeatsMap.put(seatId, showSeat);
        }

// Start the five-minute duration after acquiring all row locks.
        LocalDateTime lockTime = LocalDateTime.now();

// Now validate and lock all selected seats.
        for (UUID seatId : sortedSeatIds) {

            ShowSeatEntity showSeat = selectedSeatsMap.get(seatId);

            if (!showSeat.getShow().getId().equals(showId)) {
                throw new IllegalArgumentException(
                        "Selected seat does not belong to this show"
                );
            }

            boolean locked = showSeat.lock(userId, lockTime, 5);

            if (!locked) {
                throw new IllegalStateException(
                        "One or more selected seats are unavailable"
                );
            }
        }

// Preserve the original order selected by the user.
        List<ShowSeatEntity> selectedSeats = showSeatIds.stream()
                .map(selectedSeatsMap::get)
                .toList();

        BookingEntity booking = new BookingEntity(
                user,
                show,
                selectedSeats
        );

        return bookingJpaRepository.save(booking);
    }

    @Transactional
    public void confirmBooking(
            UUID bookingId,
            UUID paymentId,
            String transactionId
    ) {
        // 1. Validate input
        if (bookingId == null || paymentId == null) {
            throw new IllegalArgumentException(
                    "Booking ID and Payment ID cannot be null"
            );
        }

        if (transactionId == null || transactionId.isBlank()
                || transactionId.trim().length() > 150) {
            throw new IllegalArgumentException(
                    "Transaction ID must contain 1 to 150 characters"
            );
        }

        // 2. Lock booking
        BookingEntity booking = bookingJpaRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found with ID: " + bookingId
                ));

        // 3. Lock payment
        PaymentEntity payment = paymentJpaRepository
                .findByIdForUpdate(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found with ID: " + paymentId
                ));

        // 4. Validate booking and payment
        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Only pending bookings can be confirmed"
            );
        }

        if (payment.getPaymentStatus() != PaymentStatus.INITIATED) {
            throw new IllegalStateException(
                    "Only initiated payments can be confirmed"
            );
        }

        if (!Objects.equals(
                payment.getBooking().getId(),
                booking.getId()
        )) {
            throw new IllegalArgumentException(
                    "Payment does not belong to this booking"
            );
        }

        UUID userId = booking.getUser().getId();
        LocalDateTime now = LocalDateTime.now();

        // 5. Get seat IDs and lock seats in sorted order
        List<ShowSeatEntity> bookingSeats = booking.getShowSeats();

        if (bookingSeats.isEmpty()) {
            throw new IllegalStateException(
                    "Booking does not contain any seats"
            );
        }

        List<UUID> sortedSeatIds = bookingSeats.stream()
                .map(ShowSeatEntity::getId)
                .sorted()
                .toList();

        Map<UUID, ShowSeatEntity> lockedSeats = new HashMap<>();

        for (UUID seatId : sortedSeatIds) {
            ShowSeatEntity seat = showSeatJpaRepository
                    .findByIdForUpdate(seatId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Show seat not found with ID: " + seatId
                    ));

            lockedSeats.put(seatId, seat);
        }

        // Reconstruct seats in the original booking order
        List<ShowSeatEntity> seats = bookingSeats.stream()
                .map(seat -> lockedSeats.get(seat.getId()))
                .toList();

        // 6. Mark payment successful
        payment.markSuccessful(transactionId);

        // 7. Validate every seat
        boolean allSeatsValid = seats.stream().allMatch(seat ->
                seat.getStatus() == ShowSeatStatus.LOCKED
                        && userId.equals(seat.getLockedBy())
                        && seat.getLockExpiryTime() != null
                        && seat.getLockExpiryTime().isAfter(now)
        );

        // Handle invalid seats
        if (!allSeatsValid) {
            for (ShowSeatEntity seat : seats) {

                if (seat.getStatus() != ShowSeatStatus.LOCKED
                        || !userId.equals(seat.getLockedBy())) {
                    continue;
                }

                if (seat.getLockExpiryTime() == null
                        || !seat.getLockExpiryTime().isAfter(now)) {
                    seat.releaseExpiredLock(now);
                } else {
                    seat.unlock(userId, now);
                }
            }

            payment.refund();
            booking.failBooking();

            return;
        }

        // 8. Confirm all seats
        List<ShowSeatEntity> confirmedSeats = new ArrayList<>();

        for (ShowSeatEntity seat : seats) {

            boolean confirmed = seat.confirmBooking(userId, now);

            if (!confirmed) {

                // Release seats already confirmed
                for (ShowSeatEntity confirmedSeat : confirmedSeats) {
                    confirmedSeat.releaseBooking(userId);
                }

                // Unlock seats that are still locked by this user
                for (ShowSeatEntity remainingSeat : seats) {

                    if (remainingSeat.getStatus() == ShowSeatStatus.LOCKED
                            && userId.equals(remainingSeat.getLockedBy())) {

                        if (remainingSeat.getLockExpiryTime() == null
                                || !remainingSeat.getLockExpiryTime().isAfter(now)) {
                            remainingSeat.releaseExpiredLock(now);
                        } else {
                            remainingSeat.unlock(userId, now);
                        }
                    }
                }

                payment.refund();
                booking.failBooking();

                return;
            }

            confirmedSeats.add(seat);
        }

        // 9. Confirm booking
        booking.confirmBooking();

        // 10. Generate ticket
        ticketService.generateTicket(booking);
    }

    @Transactional
    public void cancelBooking(UUID userId, UUID bookingId) {

        if (userId == null || bookingId == null) {
            throw new IllegalArgumentException(
                    "User ID and Booking ID cannot be null"
            );
        }

        // 1. Lock booking
        BookingEntity booking = bookingJpaRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found: " + bookingId
                ));

        // 2. Verify ownership
        if (!booking.getUser().getId().equals(userId)) {
            throw new IllegalArgumentException(
                    "Booking does not belong to this user"
            );
        }

        UUID bookingUserId = booking.getUser().getId();
        LocalDateTime now = LocalDateTime.now();

        // 3. Lock all seats in sorted UUID order
        List<ShowSeatEntity> seats = lockBookingSeats(booking);

        // 4. Handle pending booking cancellation
        if (booking.getStatus() == BookingStatus.PENDING) {

            boolean invalidSeat = seats.stream().anyMatch(seat ->
                    seat.getStatus() != ShowSeatStatus.LOCKED
                            || !bookingUserId.equals(seat.getLockedBy())
                            || seat.getLockExpiryTime() == null
                            || !seat.getLockExpiryTime().isAfter(now)
            );

            if (invalidSeat) {
                throw new IllegalStateException(
                        "One or more seat locks are invalid or expired"
                );
            }

            for (ShowSeatEntity seat : seats) {
                seat.unlock(bookingUserId, now);
            }

            booking.cancelBooking();
            return;
        }

        // 5. Handle confirmed booking cancellation
        if (booking.getStatus() == BookingStatus.CONFIRMED) {

            // Find payment belonging to this booking
            PaymentEntity existingPayment = paymentJpaRepository
                    .findByBooking_Id(bookingId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Payment not found for booking: " + bookingId
                    ));

            // Lock payment
            PaymentEntity payment = paymentJpaRepository
                    .findByIdForUpdate(existingPayment.getId())
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Payment not found: " + existingPayment.getId()
                    ));

            if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
                throw new IllegalStateException(
                        "Only successful payments can be refunded"
                );
            }

            if (!bookingId.equals(payment.getBooking().getId())) {
                throw new IllegalArgumentException(
                        "Payment does not belong to this booking"
                );
            }

            // Validate all booked seats
            boolean invalidSeat = seats.stream().anyMatch(seat ->
                    seat.getStatus() != ShowSeatStatus.BOOKED
                            || !bookingUserId.equals(seat.getBookedBy())
            );

            if (invalidSeat) {
                throw new IllegalStateException(
                        "One or more seats cannot be released"
                );
            }

            // Refund payment locally
            payment.refund();

            // Release seats
            for (ShowSeatEntity seat : seats) {
                seat.releaseBooking(bookingUserId);
            }

            // Cancel booking and ticket
            booking.cancelBooking();
            ticketService.cancelTicketForBooking(booking);

            return;
        }

        throw new IllegalStateException(
                "Booking cannot be cancelled in its current state: "
                        + booking.getStatus()
        );
    }

    @Transactional
    public void handlePaymentFailure(UUID bookingId, UUID paymentId) {

        if (bookingId == null || paymentId == null) {
            throw new IllegalArgumentException(
                    "Booking ID and Payment ID cannot be null"
            );
        }

        // 1. Lock booking
        BookingEntity booking = bookingJpaRepository
                .findByIdForUpdate(bookingId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Booking not found: " + bookingId
                ));

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Booking must be PENDING"
            );
        }

        // 2. Lock payment
        PaymentEntity payment = paymentJpaRepository
                .findByIdForUpdate(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found: " + paymentId
                ));

        if (payment.getPaymentStatus() != PaymentStatus.INITIATED) {
            throw new IllegalStateException(
                    "Payment must be INITIATED"
            );
        }

        if (!bookingId.equals(payment.getBooking().getId())) {
            throw new IllegalArgumentException(
                    "Payment does not belong to this booking"
            );
        }

        // 3. Lock seats in sorted UUID order
        List<ShowSeatEntity> seats = lockBookingSeats(booking);

        UUID userId = booking.getUser().getId();
        LocalDateTime now = LocalDateTime.now();

        // 4. Mark payment as failed
        payment.markFailed();

        // 5. Release seats locked by this user
        for (ShowSeatEntity seat : seats) {

            if (seat.getStatus() == ShowSeatStatus.LOCKED
                    && userId.equals(seat.getLockedBy())) {

                if (seat.getLockExpiryTime() == null
                        || !seat.getLockExpiryTime().isAfter(now)) {

                    seat.releaseExpiredLock(now);

                } else {
                    seat.unlock(userId, now);
                }
            }
        }

        // 6. Mark booking as failed
        booking.failBooking();
    }

    private List<ShowSeatEntity> lockBookingSeats(
            BookingEntity booking
    ) {

        List<ShowSeatEntity> bookingSeats = booking.getShowSeats();

        if (bookingSeats.isEmpty()) {
            throw new IllegalStateException(
                    "Booking does not contain any seats"
            );
        }

        // Sort IDs to maintain consistent database lock ordering
        List<UUID> sortedSeatIds = bookingSeats.stream()
                .map(ShowSeatEntity::getId)
                .sorted()
                .toList();

        Map<UUID, ShowSeatEntity> lockedSeats = new HashMap<>();

        for (UUID seatId : sortedSeatIds) {

            ShowSeatEntity seat = showSeatJpaRepository
                    .findByIdForUpdate(seatId)
                    .orElseThrow(() -> new ResourceNotFoundException(
                            "Show seat not found: " + seatId
                    ));

            lockedSeats.put(seatId, seat);
        }

        // Return seats in their original booking order
        return bookingSeats.stream()
                .map(seat -> lockedSeats.get(seat.getId()))
                .toList();
    }
}
