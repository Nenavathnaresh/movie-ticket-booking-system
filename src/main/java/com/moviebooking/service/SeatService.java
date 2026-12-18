package com.moviebooking.service;

import com.moviebooking.domain.enums.SeatType;
import com.moviebooking.domain.model.Screen;
import com.moviebooking.domain.model.Seat;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.repository.SeatRepository;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class SeatService {
    private final SeatRepository seatRepository;
    private final ScreenService screenService;

    public SeatService(SeatRepository seatRepository, ScreenService screenService) {
        if (screenService == null){
            throw new IllegalArgumentException("ScreenService cannot be null");
        }
        if (seatRepository == null){
            throw new IllegalArgumentException("SeatRepository cannot be null");
        }
        this.seatRepository = seatRepository;
        this.screenService = screenService;
    }

    public Seat addSeat(UUID screenId, String seatNumber, String row, SeatType seatType){

        Screen screen = screenService.getScreenById(screenId);
        Seat seat = new Seat(seatNumber,row,seatType,screen);
        seatRepository.save(seat);
        return seat;
    }

    public Seat getSeatById(UUID seatId){
        if (seatId == null){
            throw new IllegalArgumentException("SeatId cannot be null");
        }
        return seatRepository.findById(seatId).orElseThrow(()-> new ResourceNotFoundException("SeatId is not found with ID " + seatId));
    }

    public List<Seat> getSeatsByScreen(UUID screenId){
        if (screenId == null){
            throw new IllegalArgumentException("ScreenId cannot be null");
        }
        Screen screen = screenService.getScreenById(screenId);
        return seatRepository.findByScreen(screen);
    }

    public List<Seat> getAllSeats(){
        return seatRepository.findAll();
    }
}
