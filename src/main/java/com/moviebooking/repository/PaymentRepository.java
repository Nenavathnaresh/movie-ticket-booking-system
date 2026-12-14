package com.moviebooking.repository;

import com.moviebooking.domain.model.Booking;
import com.moviebooking.domain.model.Payment;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class PaymentRepository {
    private final List<Payment> payments = new ArrayList<>();

    public void save(Payment payment){
        if (payment == null){
            throw new IllegalArgumentException("Payment can't be null");
        }
        boolean alreadyExists = payments.stream().anyMatch(existingPayment -> existingPayment.getId().equals(payment.getId()));
        if (alreadyExists){
            throw new IllegalArgumentException("Payment already exists");
        }
        boolean bookingAlreadyHasPayment = payments.stream()
                .anyMatch(existingPayment ->
                        existingPayment.getBooking().getId()
                                .equals(payment.getBooking().getId()));

        if (bookingAlreadyHasPayment) {
            throw new IllegalStateException( "Payment already exists for this booking" );
        }
        payments.add(payment);
    }

    public Optional<Payment> findById(UUID paymentId){
        if (paymentId == null){
            throw new IllegalArgumentException("Payment ID can't be null");
        }
        return payments.stream().filter(payment -> payment.getId().equals(paymentId)).findFirst();
    }
    public Optional<Payment> findByBooking(Booking booking) {
        if (booking == null) {
            throw new IllegalArgumentException("Booking can't be null");
        }

        return payments.stream() .filter(payment -> payment.getBooking().getId().equals(booking.getId())).findFirst();
    }
    public List<Payment> findAll(){
        return List.copyOf(payments);
    }
}
