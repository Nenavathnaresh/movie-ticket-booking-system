package com.moviebooking.service;

import com.moviebooking.domain.model.Seat;
import com.moviebooking.domain.model.Show;
import com.moviebooking.domain.model.ShowSeat;
import com.moviebooking.repository.SeatRepository;
import com.moviebooking.repository.ShowSeatRepository;
import com.moviebooking.strategy.SeatPricingStrategy;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ShowSeatGenerationService {

    private final SeatRepository seatRepository;
    private final ShowSeatRepository showSeatRepository;
    private final SeatPricingStrategy seatPricingStrategy;

    public ShowSeatGenerationService(
            SeatRepository seatRepository,
            ShowSeatRepository showSeatRepository,
            SeatPricingStrategy seatPricingStrategy) {

        // Validate all dependencies
        // Initialize all dependencies
        if (showSeatRepository == null){
            throw new IllegalArgumentException("ShowSeatRepository can't be null");
        }
        if (seatRepository == null){
            throw new IllegalArgumentException("SeatRepository can't be null");
        }
        if (seatPricingStrategy == null){
            throw new IllegalArgumentException("SeatPricingStrategy can't be null");
        }
        this.seatRepository = seatRepository;
        this.showSeatRepository = showSeatRepository;
        this.seatPricingStrategy = seatPricingStrategy;
    }

    public void generateShowSeats(Show show) {
        // Implement generation logic
        if (show == null){
            throw new IllegalArgumentException("Show can't be null");
        }
        if (showSeatRepository.existsByShow(show)) {
            throw new IllegalStateException( "ShowSeats have already been generated for this show" );
        }
        List<Seat> seats = seatRepository.findByScreen(show.getScreen());
        if (seats.isEmpty()){
            throw new IllegalStateException("No seats found for this screen");
        }

        // Phase 1: Create all ShowSeat objects
        List<ShowSeat> generatedSeats = new ArrayList<>();

        for (Seat seat : seats) {
            BigDecimal price = seatPricingStrategy.calculatePrice(seat, show);
            generatedSeats.add(new ShowSeat(show, seat, price));
        }

        // Phase 2: Save only after successful creation
        for (ShowSeat showSeat : generatedSeats) {
            showSeatRepository.save(showSeat);
        }
    }
}