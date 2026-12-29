package com.moviebooking.strategy;

import com.moviebooking.domain.model.Seat;
import com.moviebooking.domain.model.Show;
import com.moviebooking.persistence.entity.SeatEntity;
import com.moviebooking.persistence.entity.ShowEntity;

import java.math.BigDecimal;

public interface SeatPricingStrategy {
    BigDecimal calculatePrice(SeatEntity seat, ShowEntity show);
}
