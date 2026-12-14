package com.moviebooking.strategy;

import com.moviebooking.domain.model.Seat;
import com.moviebooking.domain.model.Show;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class DefaultSeatPricingStrategy implements SeatPricingStrategy{
    @Override
    public BigDecimal calculatePrice(Seat seat, Show show) {
        // Validate seat and show
        // Calculate price based on seat.getSeatType()
        if (seat == null){
            throw new IllegalArgumentException("Seat can not be null");
        }
        if (show == null){
            throw new IllegalArgumentException("Show can't be null");
        }

        return switch (seat.getSeatType()) {
            case REGULAR -> BigDecimal.valueOf(150);
            case PREMIUM -> BigDecimal.valueOf(250);
            case RECLINER -> BigDecimal.valueOf(400);
        };

    }
}
