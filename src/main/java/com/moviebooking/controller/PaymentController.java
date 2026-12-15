package com.moviebooking.controller;

import com.moviebooking.dto.PaymentRequest;
import com.moviebooking.dto.PaymentResponse;
import com.moviebooking.mapper.PaymentMapper;
import com.moviebooking.repository.PaymentRepository;
import com.moviebooking.service.BookingSearchService;
import com.moviebooking.service.PaymentService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

public class PaymentController {
    private final PaymentService paymentService;
    private final BookingSearchService bookingSearchService;
    private final PaymentRepository paymentRepository;
    private final PaymentMapper paymentMapper;

//    HTTP method	Endpoint	Responsibility
//    POST	/api/payments	Initiate payment
//    POST	/api/payments/{paymentId}/success	Simulate successful payment
//    POST	/api/payments/{paymentId}/failure	Simulate failed payment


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
            @RequestBody PaymentRequest request) {

        // 1. Validate request

        // 2. Fetch booking using bookingId

        // 3. Call paymentService.initiatePayment()

        // 4. Convert Payment into PaymentResponse

        // 5. Return HTTP 201 CREATED

    }
}
