
package com.moviebooking.persistence.entity;

import com.moviebooking.domain.enums.PaymentMethod;
import com.moviebooking.domain.enums.PaymentStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "payments",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_payment_booking",
                        columnNames = "booking_id"
                ),
                @UniqueConstraint(
                        name = "uk_payment_transaction",
                        columnNames = "transaction_id"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class PaymentEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private BookingEntity booking;

    @Column(nullable = false, precision = 10, scale = 2)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_method", nullable = false, length = 30)
    private PaymentMethod paymentMethod;

    @Enumerated(EnumType.STRING)
    @Column(name = "payment_status", nullable = false, length = 20)
    private PaymentStatus paymentStatus;

    @Column(name = "transaction_id", unique = true, length = 150)
    private String transactionId;

    @Column(name = "payment_time", nullable = false)
    private LocalDateTime paymentTime;

    public PaymentEntity(
            BookingEntity booking,
            BigDecimal amount,
            PaymentMethod paymentMethod
    ) {
        if (booking == null) {
            throw new IllegalArgumentException("Payment booking can't be null");
        }

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero"
            );
        }

        if (paymentMethod == null) {
            throw new IllegalArgumentException(
                    "Payment method can't be null"
            );
        }

        if (booking.getTotalAmount() == null ||
                amount.compareTo(booking.getTotalAmount()) != 0) {
            throw new IllegalArgumentException(
                    "Payment amount must match booking total amount"
            );
        }

        this.booking = booking;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = PaymentStatus.INITIATED;
        this.paymentTime = LocalDateTime.now();
    }

    public void markSuccessful(String transactionId) {
        if (transactionId == null || transactionId.isBlank()) {
            throw new IllegalArgumentException(
                    "Payment transaction ID can't be null or blank"
            );
        }

        if (paymentStatus != PaymentStatus.INITIATED) {
            throw new IllegalStateException(
                    "Payment must be in INITIATED state"
            );
        }

        String normalizedTransactionId = transactionId.trim();

        if (normalizedTransactionId.length() > 150) {
            throw new IllegalArgumentException(
                    "Transaction ID cannot exceed 150 characters"
            );
        }

        this.transactionId = normalizedTransactionId;
        this.paymentStatus = PaymentStatus.SUCCESS;
    }

    public void markFailed() {
        if (paymentStatus != PaymentStatus.INITIATED) {
            throw new IllegalStateException(
                    "Payment must be in INITIATED state"
            );
        }

        this.paymentStatus = PaymentStatus.FAILED;
    }

    public void refund() {
        if (paymentStatus != PaymentStatus.SUCCESS) {
            throw new IllegalStateException(
                    "Only successful payments can be refunded"
            );
        }

        this.paymentStatus = PaymentStatus.REFUNDED;
    }
}
