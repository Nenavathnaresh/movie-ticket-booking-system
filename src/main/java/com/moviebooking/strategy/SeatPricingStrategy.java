package com.moviebooking.strategy;

import com.moviebooking.domain.model.Seat;
import com.moviebooking.domain.model.Show;

import java.math.BigDecimal;

public interface SeatPricingStrategy {
    BigDecimal calculatePrice(Seat seat, Show show);
}
