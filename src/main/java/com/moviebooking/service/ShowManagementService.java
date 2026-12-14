package com.moviebooking.service;

import com.moviebooking.domain.model.Show;
import com.moviebooking.repository.ShowRepository;
import com.moviebooking.repository.ShowSeatRepository;
import org.springframework.stereotype.Service;

@Service
public class ShowManagementService {
    private final ShowSchedulingService showSchedulingService;
    private final ShowSeatGenerationService showSeatGenerationService;
    private final ShowRepository showRepository;
    private final ShowSeatRepository showSeatRepository;

    public ShowManagementService(
            ShowSchedulingService showSchedulingService,
            ShowSeatGenerationService showSeatGenerationService,
            ShowRepository showRepository,
            ShowSeatRepository showSeatRepository) {

        // Validate dependencies
        // Initialize dependencies
        if (showSchedulingService == null){
            throw new IllegalArgumentException("ShowSchedulingService can not be null");
        }
        if (showSeatGenerationService == null){
            throw new IllegalArgumentException("showSeatGenerationService can not be null");
        }
        if (showRepository == null){
            throw new IllegalArgumentException("showRepository can not be null");
        }
        if (showSeatRepository == null){
            throw new IllegalArgumentException("showSeatRepository can not be null");
        }
        this.showSchedulingService = showSchedulingService;
        this.showSeatGenerationService = showSeatGenerationService;
        this.showRepository = showRepository;
        this.showSeatRepository = showSeatRepository;
    }

    public void scheduleShow(Show show) {
        // 1. Validate show
        // 2. Schedule the show
        // 3. Generate ShowSeats
        // 4. If generation fails, rollback both operations
        if (show == null){
            throw new IllegalArgumentException("show can not be null");
        }
        boolean showScheduled = false;
        try {
            showSchedulingService.scheduleShow(show);
            showScheduled = true;
            showSeatGenerationService.generateShowSeats(show);
        }catch (RuntimeException exception){
            if (showScheduled){
                showSeatRepository.deleteByShow(show);
                showRepository.delete(show);
            }
            throw exception;
        }



    }
}
