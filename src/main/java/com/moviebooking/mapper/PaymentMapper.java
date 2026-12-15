package com.moviebooking.mapper;

import com.moviebooking.domain.model.Payment;
import com.moviebooking.dto.PaymentResponse;
import org.springframework.stereotype.Component;

@Component
public class PaymentMapper {
    public PaymentResponse toResponse(Payment payment){
        if (payment == null){
            throw new IllegalArgumentException("Payment cannot be null");
        }
        return new PaymentResponse(
                payment.getId(),
                payment.getBooking().getId(),
                payment.getAmount(),
                payment.getPaymentMethod(),
                payment.getPaymentStatus(),
                payment.getTransactionId(),
                payment.getPaymentTime()
        );
    }
}
