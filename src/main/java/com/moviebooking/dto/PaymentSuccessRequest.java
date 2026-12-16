package com.moviebooking.dto;

import jakarta.validation.constraints.NotBlank;

public class PaymentSuccessRequest {

    @NotBlank(message = "Transaction ID is required")
    private final String transactionId;

    public PaymentSuccessRequest(String transactionId) {
        this.transactionId = transactionId == null  ? null : transactionId.trim();
    }

    public String getTransactionId() {
        return transactionId;
    }
}
