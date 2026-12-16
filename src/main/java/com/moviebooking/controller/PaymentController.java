package com.moviebooking.controller;

import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.Payment;
import com.moviebooking.dto.PaymentRequest;
import com.moviebooking.dto.PaymentResponse;
import com.moviebooking.dto.PaymentSuccessRequest;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.mapper.PaymentMapper;
import com.moviebooking.repository.PaymentRepository;
import com.moviebooking.service.BookingSearchService;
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
    private final BookingSearchService bookingSearchService;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;

    public PaymentController(PaymentService paymentService, BookingSearchService bookingSearchService, PaymentRepository paymentRepository, PaymentMapper paymentMapper) {
        if (paymentMapper == null){
            throw new IllegalArgumentException("PaymentMapper cannot be null");
        }if (bookingSearchService == null){
            throw new IllegalArgumentException("BookingSearchService cannot be null");
        }if (paymentRepository == null){
            throw new IllegalArgumentException("PaymentRepository cannot be null");
        }if (paymentService == null){
            throw new IllegalArgumentException("PaymentService cannot be null");
        }
        this.paymentService = paymentService;
        this.bookingSearchService = bookingSearchService;
        this.paymentRepository = paymentRepository;
        this.paymentMapper = paymentMapper;
    }

    @PostMapping("/payments")
    public ResponseEntity<PaymentResponse> initiatePayment(
            @Valid @RequestBody PaymentRequest request) {

        Booking booking = bookingSearchService.getBookingById(request.getBookingId());
        Payment payment = paymentService.initiatePayment(booking,request.getPaymentMethod());
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(paymentMapper.toResponse(payment));
    }

    @PostMapping("/payments/{paymentId}/success")
    public ResponseEntity<PaymentResponse> handlePaymentSuccess(
            @PathVariable UUID paymentId,
            @Valid @RequestBody PaymentSuccessRequest request) {

        // Fetch payment using application-generated UUID
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found with ID: " + paymentId
                ));

        // Get associated booking
        Booking booking = payment.getBooking();

        // Process successful payment
        paymentService.handlePaymentSuccess(
                booking,
                payment,
                request.getTransactionId()
        );

        // Return updated payment response
        PaymentResponse response = paymentMapper.toResponse(payment);

        return ResponseEntity.ok(response);
    }

    @PostMapping("/payments/{paymentId}/failure")
    public ResponseEntity<PaymentResponse> handlePaymentFailure( @PathVariable UUID paymentId ) {

        // Fetch payment using application-generated UUID
        Payment payment = paymentRepository.findById(paymentId)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Payment not found with ID: " + paymentId
                ));

        // Get associated booking
        Booking booking = payment.getBooking();

        // Process failure payment
        paymentService.handlePaymentFailure( booking, payment);

        // Return updated payment response
        PaymentResponse response = paymentMapper.toResponse(payment);

        return ResponseEntity.ok(response);
    }


}
