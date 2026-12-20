
package com.moviebooking.service;

import com.moviebooking.domain.enums.ShowSeatStatus;
import com.moviebooking.persistence.entity.ShowEntity;
import com.moviebooking.persistence.entity.ShowSeatEntity;
import com.moviebooking.persistence.repository.ShowSeatJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ShowSeatAvailabilityService {

    private final ShowSeatJpaRepository showSeatJpaRepository;

    public ShowSeatAvailabilityService(
            ShowSeatJpaRepository showSeatJpaRepository
    ) {
        if (showSeatJpaRepository == null) {
            throw new IllegalArgumentException(
                    "ShowSeatJpaRepository cannot be null"
            );
        }

        this.showSeatJpaRepository = showSeatJpaRepository;
    }

    @Transactional(readOnly = true)
    public List<ShowSeatEntity> getSeatAvailability(ShowEntity show) {

        validateShow(show);

        return showSeatJpaRepository.findByShow_Id(show.getId());
    }

    @Transactional(readOnly = true)
    public List<ShowSeatEntity> getAvailableSeats(ShowEntity show) {

        validateShow(show);

        return showSeatJpaRepository.findByShow_IdAndStatus(
                show.getId(),
                ShowSeatStatus.AVAILABLE
        );
    }

    private void validateShow(ShowEntity show) {

        if (show == null) {
            throw new IllegalArgumentException(
                    "Show cannot be null"
            );
        }

        if (show.getId() == null) {
            throw new IllegalArgumentException(
                    "Show must be persisted"
            );
        }
    }
}
