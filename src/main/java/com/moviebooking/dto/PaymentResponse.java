package com.moviebooking.dto;

import com.moviebooking.domain.enums.PaymentMethod;
import com.moviebooking.domain.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class PaymentResponse {
    private final UUID paymentId;
    private final UUID bookingId;
    private final BigDecimal amount;
    private final PaymentMethod paymentMethod;
    private final PaymentStatus paymentStatus;
    private final String transactionId;
    private final LocalDateTime paymentTime;

    public PaymentResponse(UUID paymentId, UUID bookingId, BigDecimal amount, PaymentMethod paymentMethod, PaymentStatus paymentStatus, String transactionId, LocalDateTime paymentTime) {
        this.paymentId = paymentId;
        this.bookingId = bookingId;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = paymentStatus;
        this.transactionId = transactionId;
        this.paymentTime = paymentTime;
    }

    public UUID getPaymentId() {
        return paymentId;
    }

    public UUID getBookingId() {
        return bookingId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }

    public PaymentStatus getPaymentStatus() {
        return paymentStatus;
    }

    public String getTransactionId() {
        return transactionId;
    }

    public LocalDateTime getPaymentTime() {
        return paymentTime;
    }
}
