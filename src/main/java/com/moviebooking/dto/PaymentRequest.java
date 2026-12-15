package com.moviebooking.dto;

import com.moviebooking.domain.enums.PaymentMethod;

import java.util.UUID;

public class PaymentRequest {
    private final UUID bookingId;
    private final PaymentMethod paymentMethod;

    public PaymentRequest(UUID bookingId, PaymentMethod paymentMethod) {
        if (bookingId == null) {
            throw new IllegalArgumentException("Booking ID cannot be null");
        }
        if (paymentMethod == null) {
            throw new IllegalArgumentException("Payment method cannot be null");
        }

        this.bookingId = bookingId;
        this.paymentMethod = paymentMethod;
    }

    public UUID getBookingId() {
        return bookingId;
    }

    public PaymentMethod getPaymentMethod() {
        return paymentMethod;
    }
}
