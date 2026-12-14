package com.moviebooking.service;

import com.moviebooking.domain.model.Show;
import com.moviebooking.repository.ShowRepository;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ShowSchedulingService {
    private final ShowRepository showRepository;

    public ShowSchedulingService(ShowRepository showRepository) {
        if (showRepository == null) {
            throw new IllegalArgumentException("ShowRepository cannot be null");
        }
        this.showRepository = showRepository;
    }

    public void scheduleShow(Show newShow) {
        // 1. Validate newShow
        // 2. Find existing shows for the same screen
        // 3. Check whether the new show overlaps with any existing show
        // 4. If overlap exists, throw IllegalStateException
        // 5. Otherwise, save the new show
        if (newShow == null){
            throw new IllegalArgumentException("Show cannot be null");
        }
        List<Show> existingShows = showRepository.findByScreen(newShow.getScreen());
        for (Show existingShow : existingShows){
            boolean overlaps = newShow.getStartTime().isBefore(existingShow.getEndTime())
                    && newShow.getEndTime().isAfter(existingShow.getStartTime());
            if (overlaps){
                throw new IllegalStateException("Screen is already occupied during this time");
            }
        }
        showRepository.save(newShow);
    }
}
