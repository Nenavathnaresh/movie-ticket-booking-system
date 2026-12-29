package com.moviebooking.repository;

import com.moviebooking.domain.model.Seat;
import com.moviebooking.domain.model.Screen;
import org.springframework.stereotype.Repository;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class SeatRepository {

    private final List<Seat> seats = new ArrayList<>();

    public void save(Seat seat) {
        if (seat == null){
            throw new IllegalArgumentException("Seat can't be null");
        }
        boolean alreadyExists = seats.stream().anyMatch(existingSeat-> existingSeat.getId().equals(seat.getId()));
        if (alreadyExists){
            throw new IllegalArgumentException("Seat already exists");
        }
        boolean duplicateSeatNumber = seats.stream()
                .anyMatch(existingSeat ->
                        existingSeat.getSeatNumber().equalsIgnoreCase(seat.getSeatNumber())
                                && existingSeat.getScreen().getId()
                                .equals(seat.getScreen().getId())
                );

        if (duplicateSeatNumber) {
            throw new IllegalArgumentException("Seat number already exists in this screen" );
        }
        seats.add(seat);
    }

    public Optional<Seat> findById(UUID id){
        if (id == null){
            throw new IllegalArgumentException("Seat ID cannot be null");
        }
        return seats.stream().filter(seat -> seat.getId().equals(id)).findFirst();
    }

    public Optional<Seat> findBySeatNumberAndScreen(String seatNumber, Screen screen){
        if (screen == null){
            throw new IllegalArgumentException("Screen cannot be null");
        }
        if (seatNumber == null || seatNumber.isBlank()){
            throw new IllegalArgumentException("SeatNumber cannot be null or blank");
        }
        return seats.stream().filter(seat -> seat.getSeatNumber().equalsIgnoreCase(seatNumber.trim()) && seat.getScreen().getId().equals(screen.getId())).findFirst();
    }

    public List<Seat> findByScreen(Screen screen) {

        if (screen == null){
            throw new IllegalArgumentException("Screen can't be null");
        }
        return seats.stream().filter(seat -> seat.getScreen().getId().equals(screen.getId())).toList();
    }

    public List<Seat> findAll(){
        return List.copyOf(seats);
    }
}