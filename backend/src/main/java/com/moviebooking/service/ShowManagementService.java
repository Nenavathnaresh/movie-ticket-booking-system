
package com.moviebooking.service;

import com.moviebooking.persistence.entity.ShowEntity;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ShowManagementService {

    private final ShowSchedulingService showSchedulingService;
    private final ShowSeatGenerationService showSeatGenerationService;

    public ShowManagementService(
            ShowSchedulingService showSchedulingService,
            ShowSeatGenerationService showSeatGenerationService
    ) {
        if (showSchedulingService == null ||
                showSeatGenerationService == null) {
            throw new IllegalArgumentException(
                    "Service dependencies cannot be null"
            );
        }

        this.showSchedulingService = showSchedulingService;
        this.showSeatGenerationService = showSeatGenerationService;
    }

    @Transactional
    public ShowEntity scheduleShow(ShowEntity show) {
        ShowEntity savedShow =
                showSchedulingService.scheduleShow(show);

        showSeatGenerationService.generateShowSeats(savedShow);

        return savedShow;
    }
}
