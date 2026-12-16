package com.moviebooking.service;

import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.enums.PaymentMethod;
import com.moviebooking.domain.enums.PaymentStatus;
import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.Payment;
import com.moviebooking.repository.PaymentRepository;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {
    private  final PaymentRepository paymentRepository;
    private final BookingService bookingService;

    public PaymentService(PaymentRepository paymentRepository, BookingService bookingService) {
        if (paymentRepository == null){
            throw new IllegalArgumentException("Payment Repository can't be null");
        }
        if (bookingService == null){
            throw new IllegalArgumentException("BookingService can't be null");
        }
        this.paymentRepository = paymentRepository;
        this.bookingService = bookingService;
    }

    public Payment initiatePayment(Booking booking, PaymentMethod paymentMethod) {
        if (booking == null){
            throw new IllegalArgumentException("Booking can't be null");
        }
        if (booking.getStatus() != BookingStatus.PENDING){
            throw new IllegalStateException("Booking should be in Pending");
        }
        if (paymentMethod == null){
            throw new IllegalArgumentException("Payment Method can't be null");
        }
        Payment payment = new Payment(booking, booking.getTotalAmount(),paymentMethod);
        paymentRepository.save(payment);
        return payment;
    }

    public void handlePaymentSuccess( Booking booking, Payment payment, String transactionId) {
        if (booking == null){
            throw new IllegalArgumentException("Booking can't be null");
        }
        if (payment == null){
            throw new IllegalArgumentException("Payment can't be null");
        }
        if (payment.getPaymentStatus() != PaymentStatus.INITIATED) {
            throw new IllegalStateException( "Payment must be INITIATED" );
        }
        if (transactionId == null || transactionId.isBlank()){
            throw new IllegalArgumentException("TransactionId can't be null or blank");
        }
        if (!payment.getBooking().getId().equals(booking.getId())){
            throw new IllegalStateException("Payment doesn't belong to booking");
        }
        bookingService.confirmBooking(booking,payment,transactionId);

    }

    public void handlePaymentFailure(Booking booking, Payment payment) {
        if (booking == null){
            throw new IllegalArgumentException("Booking can't be null");
        }
        if (payment == null){
            throw new IllegalArgumentException("Payment can't be null");
        }
        if (!payment.getBooking().getId().equals(booking.getId())){
            throw new IllegalStateException("Payment doesn't belong to booking");
        }
        if (booking.getStatus() != BookingStatus.PENDING){
            throw new IllegalStateException("Booking status must be in Pending");
        }
        if (payment.getPaymentStatus() != PaymentStatus.INITIATED) {
            throw new IllegalStateException( "Payment must be INITIATED" );
        }
        bookingService.handlePaymentFailure(booking,payment);

    }

    public void cancelBooking(Booking booking, Payment payment) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking cannot be null");
        }

        if (booking.getStatus() == BookingStatus.CONFIRMED) {
            if (payment == null) {
                throw new IllegalArgumentException( "Payment is required for confirmed booking cancellation" );
            }

            if (payment.getPaymentStatus() != PaymentStatus.SUCCESS) {
                throw new IllegalStateException( "Payment must be successful before cancellation");
            }

            if (!payment.getBooking().getId().equals(booking.getId())) {
                throw new IllegalStateException("Payment doesn't belong to booking");
            }
        }

        bookingService.cancelBooking(booking, payment);
    }
}
