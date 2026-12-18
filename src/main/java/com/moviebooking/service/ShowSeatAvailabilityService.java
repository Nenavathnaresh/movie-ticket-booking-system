package com.moviebooking.service;

import com.moviebooking.domain.enums.ShowSeatStatus;
import com.moviebooking.domain.model.Show;
import com.moviebooking.domain.model.ShowSeat;
import com.moviebooking.repository.ShowSeatRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShowSeatAvailabilityService {

    private final ShowSeatRepository showSeatRepository;

    public ShowSeatAvailabilityService(ShowSeatRepository showSeatRepository) {
        if (showSeatRepository == null){
            throw new IllegalArgumentException("ShowSeatRepository can't be null");
        }
        this.showSeatRepository = showSeatRepository;
    }

    public List<ShowSeat> getSeatAvailability(Show show) {
        if (show == null){
            throw new IllegalArgumentException("Show can't be null");
        }
        return showSeatRepository.findByShow(show);
    }

    public List<ShowSeat> getAvailableSeats(Show show) {
        if (show == null) {
            throw new IllegalArgumentException("Show cannot be null");
        }

        return showSeatRepository.findByShow(show)
                .stream()
                .filter(showSeat -> showSeat.getStatus() == ShowSeatStatus.AVAILABLE)
                .toList();
    }
}
