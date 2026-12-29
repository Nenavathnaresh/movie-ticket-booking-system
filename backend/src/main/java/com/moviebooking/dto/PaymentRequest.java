package com.moviebooking.dto;

import com.moviebooking.domain.enums.PaymentMethod;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public class PaymentRequest {

    @NotNull(message = "Booking ID is required")
    private final UUID bookingId;

    @NotNull(message = "Payment method is required")
    private final PaymentMethod paymentMethod;

    public PaymentRequest(UUID bookingId, PaymentMethod paymentMethod) {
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
