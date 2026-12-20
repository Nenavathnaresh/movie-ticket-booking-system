
package com.moviebooking.service;

import com.moviebooking.domain.enums.ScreenType;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.ScreenEntity;
import com.moviebooking.persistence.entity.TheatreEntity;
import com.moviebooking.persistence.repository.ScreenJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ScreenService {

    private final ScreenJpaRepository screenJpaRepository;
    private final TheatreService theatreService;

    public ScreenService(
            ScreenJpaRepository screenJpaRepository,
            TheatreService theatreService
    ) {
        if (screenJpaRepository == null) {
            throw new IllegalArgumentException(
                    "ScreenJpaRepository cannot be null"
            );
        }

        if (theatreService == null) {
            throw new IllegalArgumentException(
                    "TheatreService cannot be null"
            );
        }

        this.screenJpaRepository = screenJpaRepository;
        this.theatreService = theatreService;
    }

    @Transactional
    public ScreenEntity addScreen(
            UUID theatreId,
            String name,
            ScreenType screenType
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Screen name is required");
        }

        if (screenType == null) {
            throw new IllegalArgumentException("Screen type is required");
        }

        TheatreEntity theatre =
                theatreService.getTheatreById(theatreId);

        ScreenEntity screen =
                new ScreenEntity(name.trim(), screenType, theatre);

        return screenJpaRepository.save(screen);
    }

    @Transactional(readOnly = true)
    public ScreenEntity getScreenById(UUID screenId) {

        if (screenId == null) {
            throw new IllegalArgumentException(
                    "ScreenId cannot be null"
            );
        }

        return screenJpaRepository.findById(screenId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Screen not found with ID: " + screenId
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<ScreenEntity> getScreensByTheatre(UUID theatreId) {

        if (theatreId == null) {
            throw new IllegalArgumentException(
                    "TheatreId cannot be null"
            );
        }

        // Also verifies that the theatre exists.
        theatreService.getTheatreById(theatreId);

        return screenJpaRepository.findByTheatre_Id(theatreId);
    }

    @Transactional(readOnly = true)
    public List<ScreenEntity> getAllScreens() {
        return screenJpaRepository.findAll();
    }
}
