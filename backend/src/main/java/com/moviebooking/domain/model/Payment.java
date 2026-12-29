package com.moviebooking.domain.model;

import com.moviebooking.domain.enums.PaymentMethod;
import com.moviebooking.domain.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Payment {
    private final UUID id;
    private final Booking booking;
    private final BigDecimal amount;
    private final PaymentMethod paymentMethod;
    private PaymentStatus paymentStatus;
    private String transactionId;
    private final LocalDateTime paymentTime;

    public Payment(Booking booking, BigDecimal amount, PaymentMethod paymentMethod) {
        if (booking == null){
            throw new IllegalArgumentException("Payment booking can't be null");
        }
        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0 ){
            throw new IllegalArgumentException("Payment amount can not be null or less than or equal to zero");
        }
        if (paymentMethod == null){
            throw new IllegalArgumentException("Payment method can not be null");
        }
        if (amount.compareTo(booking.getTotalAmount()) != 0) {
            throw new IllegalArgumentException("Payment amount must match booking total amount");
        }
        this.id = UUID.randomUUID();
        this.booking = booking;
        this.amount = amount;
        this.paymentMethod = paymentMethod;
        this.paymentStatus = PaymentStatus.INITIATED;
        this.paymentTime = LocalDateTime.now();
    }

    public void markSuccessful(String transactionId){
        if (transactionId == null || transactionId.isBlank()){
            throw new IllegalArgumentException("Payment transaction ID can't be null or blank");
        }
        if (paymentStatus != PaymentStatus.INITIATED) {
            throw new IllegalStateException("Payment must be in INITIATED state");
        }
        this.transactionId = transactionId;
        paymentStatus = PaymentStatus.SUCCESS;
    }

    public void markFailed(){
        if (paymentStatus != PaymentStatus.INITIATED) {
            throw new IllegalStateException("Payment must be in INITIATED state");
        }
        paymentStatus = PaymentStatus.FAILED;
    }

    public void refund() {
        if (paymentStatus != PaymentStatus.SUCCESS) {
            throw new IllegalStateException("Only successful payments can be refunded");
        }

        paymentStatus = PaymentStatus.REFUNDED;
    }

    public UUID getId() {
        return id;
    }

    public Booking getBooking() {
        return booking;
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
