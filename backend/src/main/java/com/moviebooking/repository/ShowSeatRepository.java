package com.moviebooking.repository;

import com.moviebooking.domain.enums.ShowSeatStatus;
import com.moviebooking.domain.model.Show;
import com.moviebooking.domain.model.ShowSeat;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
public class ShowSeatRepository {
    private final List<ShowSeat> showSeats = new ArrayList<>();

    public void save(ShowSeat showSeat) {
        if (showSeat == null) {
            throw new IllegalArgumentException("ShowSeat cannot be null");
        }

        boolean alreadyExists = showSeats.stream().anyMatch(existing ->
                existing.getId().equals(showSeat.getId())
                        || (
                        existing.getShow().getId().equals(showSeat.getShow().getId())
                                && existing.getSeat().getId().equals(showSeat.getSeat().getId())
                )
        );

        if (alreadyExists) {
            throw new IllegalArgumentException(
                    "Duplicate ShowSeat record"
            );
        }

        showSeats.add(showSeat);
    }

    public List<ShowSeat> findExpiredLockedSeats(LocalDateTime now){
        if (now == null) {
            throw new IllegalArgumentException("Current time cannot be null");
        }
        return showSeats.stream()
                .filter(showSeat -> showSeat.getStatus() == ShowSeatStatus.LOCKED)
                .filter(showSeat -> showSeat.getLockExpiryTime() != null)
                .filter(showSeat -> !showSeat.getLockExpiryTime().isAfter(now))
                .toList();
    }

    public boolean existsByShow(Show show) {
        if (show == null) {
            throw new IllegalArgumentException("Show cannot be null");
        }

        return showSeats.stream().anyMatch(showSeat -> showSeat.getShow().getId().equals(show.getId()));
    }

    public void deleteByShow(Show show) {
        if (show == null) {
            throw new IllegalArgumentException("Show cannot be null");
        }

        showSeats.removeIf(showSeat -> showSeat.getShow().getId().equals(show.getId()));
    }

    public List<ShowSeat> findByShow(Show show) {
        if (show == null){
            throw new IllegalArgumentException("Show cannot be null");
        }
        return showSeats.stream().filter(showSeat -> showSeat.getShow().getId().equals(show.getId())).toList();
    }

    public Optional<ShowSeat> findById(UUID showSeatId) {
        if (showSeatId == null) {
            throw new IllegalArgumentException("ShowSeat ID cannot be null");
        }

        return showSeats.stream()
                .filter(showSeat -> showSeat.getId().equals(showSeatId))
                .findFirst();
    }
}
