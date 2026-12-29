
package com.moviebooking.service;

import com.moviebooking.persistence.entity.SeatEntity;
import com.moviebooking.persistence.entity.ShowEntity;
import com.moviebooking.persistence.entity.ShowSeatEntity;
import com.moviebooking.persistence.repository.SeatJpaRepository;
import com.moviebooking.persistence.repository.ShowSeatJpaRepository;
import com.moviebooking.strategy.SeatPricingStrategy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

@Service
public class ShowSeatGenerationService {

    private final SeatJpaRepository seatJpaRepository;
    private final ShowSeatJpaRepository showSeatJpaRepository;
    private final SeatPricingStrategy seatPricingStrategy;

    public ShowSeatGenerationService(
            SeatJpaRepository seatJpaRepository,
            ShowSeatJpaRepository showSeatJpaRepository,
            SeatPricingStrategy seatPricingStrategy
    ) {
        if (seatJpaRepository == null) {
            throw new IllegalArgumentException(
                    "SeatJpaRepository cannot be null"
            );
        }

        if (showSeatJpaRepository == null) {
            throw new IllegalArgumentException(
                    "ShowSeatJpaRepository cannot be null"
            );
        }

        if (seatPricingStrategy == null) {
            throw new IllegalArgumentException(
                    "SeatPricingStrategy cannot be null"
            );
        }

        this.seatJpaRepository = seatJpaRepository;
        this.showSeatJpaRepository = showSeatJpaRepository;
        this.seatPricingStrategy = seatPricingStrategy;
    }

    @Transactional
    public void generateShowSeats(ShowEntity show) {

        if (show == null) {
            throw new IllegalArgumentException(
                    "Show cannot be null"
            );
        }

        if (show.getId() == null) {
            throw new IllegalArgumentException(
                    "Show must be persisted before generating seats"
            );
        }

        if (showSeatJpaRepository.existsByShow_Id(show.getId())) {
            throw new IllegalStateException(
                    "ShowSeats have already been generated for this show"
            );
        }

        List<SeatEntity> seats =
                seatJpaRepository.findByScreen_Id(
                        show.getScreen().getId()
                );

        if (seats.isEmpty()) {
            throw new IllegalStateException(
                    "No seats found for this screen"
            );
        }

        List<ShowSeatEntity> generatedSeats = new ArrayList<>();

        for (SeatEntity seat : seats) {

            BigDecimal price =
                    seatPricingStrategy.calculatePrice(seat, show);

            ShowSeatEntity showSeat =
                    new ShowSeatEntity(show, seat, price);

            generatedSeats.add(showSeat);
        }

        showSeatJpaRepository.saveAll(generatedSeats);
    }
}
