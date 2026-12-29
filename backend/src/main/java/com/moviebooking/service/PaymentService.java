
package com.moviebooking.service;

import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.enums.PaymentMethod;
import com.moviebooking.exception.AccessDeniedException;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.BookingEntity;
import com.moviebooking.persistence.entity.PaymentEntity;
import com.moviebooking.persistence.entity.UserEntity;
import com.moviebooking.persistence.repository.PaymentJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Objects;
import java.util.UUID;

@Service
public class PaymentService {

    private final PaymentJpaRepository paymentJpaRepository;
    private final BookingSearchService bookingSearchService;
    private final BookingService bookingService;

    public PaymentService(
            PaymentJpaRepository paymentJpaRepository,
            BookingSearchService bookingSearchService,
            BookingService bookingService
    ) {
        this.paymentJpaRepository =
                Objects.requireNonNull(paymentJpaRepository);
        this.bookingSearchService =
                Objects.requireNonNull(bookingSearchService);
        this.bookingService =
                Objects.requireNonNull(bookingService);
    }

    @Transactional
    public PaymentEntity initiatePayment(
            UUID bookingId,
            PaymentMethod paymentMethod,
            UserEntity currentUser
    ) {
        if (bookingId == null) {
            throw new IllegalArgumentException("BookingId cannot be null");
        }

        if (paymentMethod == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }

        if (currentUser == null) {
            throw new IllegalArgumentException("Current user cannot be null");
        }

        BookingEntity booking =
                bookingSearchService.getBookingById(bookingId);

        boolean isAdmin = currentUser.getRole() ==
                com.moviebooking.domain.enums.UserRole.ADMIN;

        if (!isAdmin &&
                !booking.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException(
                    "You are not allowed to pay for this booking"
            );
        }

        if (booking.getStatus() != BookingStatus.PENDING) {
            throw new IllegalStateException(
                    "Booking must be PENDING to initiate payment"
            );
        }

        if (paymentJpaRepository.existsByBooking_Id(bookingId)) {
            throw new IllegalStateException(
                    "Payment already exists for this booking"
            );
        }

        PaymentEntity payment = new PaymentEntity(
                booking,
                booking.getTotalAmount(),
                paymentMethod
        );

        return paymentJpaRepository.save(payment);
    }

    public void handlePaymentSuccess(
            UUID bookingId,
            UUID paymentId,
            String transactionId
    ) {
        validatePaymentIds(bookingId, paymentId);

        if (transactionId == null || transactionId.isBlank()) {
            throw new IllegalArgumentException(
                    "TransactionId cannot be null or blank"
            );
        }

        String normalizedTransactionId = transactionId.trim();

        if (normalizedTransactionId.length() > 150) {
            throw new IllegalArgumentException(
                    "TransactionId cannot exceed 150 characters"
            );
        }

        bookingService.confirmBooking(
                bookingId,
                paymentId,
                normalizedTransactionId
        );
    }

    public void handlePaymentFailure(
            UUID bookingId,
            UUID paymentId
    ) {
        validatePaymentIds(bookingId, paymentId);

        // BookingService handles payment failure and seat release.
        bookingService.handlePaymentFailure(
                bookingId,
                paymentId
        );
    }

    private void validatePaymentIds(UUID bookingId, UUID paymentId) {
        if (bookingId == null) {
            throw new IllegalArgumentException("BookingId cannot be null");
        }

        if (paymentId == null) {
            throw new IllegalArgumentException("PaymentId cannot be null");
        }
    }

    @Transactional(readOnly = true)
    public PaymentEntity getPaymentById(UUID paymentId) {

        if (paymentId == null) {
            throw new IllegalArgumentException("PaymentId cannot be null");
        }

        return paymentJpaRepository.findWithBookingById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found with ID: " + paymentId
                ));
    }
}
