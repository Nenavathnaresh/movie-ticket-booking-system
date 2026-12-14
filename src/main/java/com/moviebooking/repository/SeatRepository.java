package com.moviebooking.repository;

import com.moviebooking.domain.model.Seat;
import com.moviebooking.domain.model.Screen;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;

@Repository
public class SeatRepository {

    private final List<Seat> seats = new ArrayList<>();

    public void save(Seat seat) {
        // Validate and save
        if (seat == null){
            throw new IllegalArgumentException("Seat can't be null");
        }
        seats.add(seat);
    }

    public List<Seat> findByScreen(Screen screen) {
        // Validate screen
        // Return seats belonging to this screen
        if (screen == null){
            throw new IllegalArgumentException("Screen can't be null");
        }
        return seats.stream().filter(seat -> seat.getScreen().equals(screen)).toList();
    }
}