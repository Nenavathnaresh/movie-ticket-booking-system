
package com.moviebooking.controller;

import com.moviebooking.dto.ApiResponse;
import com.moviebooking.dto.PaymentRequest;
import com.moviebooking.dto.PaymentResponse;
import com.moviebooking.dto.PaymentSuccessRequest;
import com.moviebooking.mapper.PaymentMapper;
import com.moviebooking.persistence.entity.PaymentEntity;
import com.moviebooking.service.PaymentService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api")
public class PaymentController {

    private final PaymentService paymentService;
    private final PaymentMapper paymentMapper;

    public PaymentController(
            PaymentService paymentService,
            PaymentMapper paymentMapper
    ) {
        this.paymentService = paymentService;
        this.paymentMapper = paymentMapper;
    }

    @PostMapping("/payments")
    public ResponseEntity<ApiResponse<PaymentResponse>> initiatePayment(
            @Valid @RequestBody PaymentRequest request
    ) {
        PaymentEntity payment = paymentService.initiatePayment(
                request.getBookingId(),
                request.getPaymentMethod()
        );

        PaymentResponse paymentResponse =
                paymentMapper.toResponse(payment);

        ApiResponse<PaymentResponse> response =
                ApiResponse.success(
                        "Payment initiated successfully",
                        paymentResponse
                );

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @PostMapping("/payments/{paymentId}/success")
    public ResponseEntity<ApiResponse<PaymentResponse>> handlePaymentSuccess(
            @PathVariable UUID paymentId,
            @Valid @RequestBody PaymentSuccessRequest request
    ) {
        PaymentEntity payment =
                paymentService.getPaymentById(paymentId);

        UUID bookingId = payment.getBooking().getId();

        paymentService.handlePaymentSuccess(
                bookingId,
                paymentId,
                request.getTransactionId()
        );

        // Retrieve updated payment after processing.
        PaymentEntity updatedPayment =
                paymentService.getPaymentById(paymentId);

        PaymentResponse paymentResponse =
                paymentMapper.toResponse(updatedPayment);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Payment completed successfully",
                        paymentResponse
                )
        );
    }

    @PostMapping("/payments/{paymentId}/failure")
    public ResponseEntity<ApiResponse<PaymentResponse>> handlePaymentFailure(
            @PathVariable UUID paymentId
    ) {
        PaymentEntity payment =
                paymentService.getPaymentById(paymentId);

        UUID bookingId = payment.getBooking().getId();

        paymentService.handlePaymentFailure(
                bookingId,
                paymentId
        );

        // Retrieve updated payment after processing.
        PaymentEntity updatedPayment =
                paymentService.getPaymentById(paymentId);

        PaymentResponse paymentResponse =
                paymentMapper.toResponse(updatedPayment);

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Payment failure processed",
                        paymentResponse
                )
        );
    }
}
