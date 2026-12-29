
package com.moviebooking.service;

import com.moviebooking.domain.enums.SeatType;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.ScreenEntity;
import com.moviebooking.persistence.entity.SeatEntity;
import com.moviebooking.persistence.repository.SeatJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SeatService {

    private final SeatJpaRepository seatJpaRepository;
    private final ScreenService screenService;

    public SeatService(SeatJpaRepository seatJpaRepository,
                       ScreenService screenService) {
        if (seatJpaRepository == null) {
            throw new IllegalArgumentException("SeatJpaRepository cannot be null");
        }
        if (screenService == null) {
            throw new IllegalArgumentException("ScreenService cannot be null");
        }

        this.seatJpaRepository = seatJpaRepository;
        this.screenService = screenService;
    }

    @Transactional
    public SeatEntity addSeat(UUID screenId, String seatNumber,
                              String row, SeatType seatType) {

        ScreenEntity screen = screenService.getScreenById(screenId);

        SeatEntity seat = new SeatEntity(
                seatNumber,
                row,
                seatType,
                screen
        );

        return seatJpaRepository.save(seat);
    }

    @Transactional(readOnly = true)
    public SeatEntity getSeatById(UUID seatId) {
        if (seatId == null) {
            throw new IllegalArgumentException("SeatId cannot be null");
        }

        return seatJpaRepository.findById(seatId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "SeatId is not found with ID " + seatId
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<SeatEntity> getSeatsByScreen(UUID screenId) {
        if (screenId == null) {
            throw new IllegalArgumentException("ScreenId cannot be null");
        }

        // Also verifies that the screen exists.
        screenService.getScreenById(screenId);

        return seatJpaRepository.findByScreen_Id(screenId);
    }

    @Transactional(readOnly = true)
    public List<SeatEntity> getAllSeats() {
        return seatJpaRepository.findAll();
    }
}
