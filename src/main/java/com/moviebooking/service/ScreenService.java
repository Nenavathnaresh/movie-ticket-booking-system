
package com.moviebooking.service;

import com.moviebooking.domain.enums.ScreenStatus;
import com.moviebooking.domain.enums.ScreenType;
import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.ScreenEntity;
import com.moviebooking.persistence.entity.TheatreEntity;
import com.moviebooking.persistence.repository.ScreenJpaRepository;
import com.moviebooking.persistence.repository.SeatJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class ScreenService {

    private final ScreenJpaRepository screenJpaRepository;
    private final SeatJpaRepository seatJpaRepository;
    private final TheatreService theatreService;

    public ScreenService(
            ScreenJpaRepository screenJpaRepository,
            SeatJpaRepository seatJpaRepository,
            TheatreService theatreService
    ) {
        if (screenJpaRepository == null
                || seatJpaRepository == null
                || theatreService == null) {
            throw new IllegalArgumentException(
                    "Service dependencies cannot be null"
            );
        }

        this.screenJpaRepository = screenJpaRepository;
        this.seatJpaRepository = seatJpaRepository;
        this.theatreService = theatreService;
    }

    // CREATE SCREEN
    @Transactional
    public ScreenEntity addScreen(
            UUID theatreId,
            String name,
            ScreenType screenType,
            int displayOrder
    ) {
        validateScreenDetails(name, screenType, displayOrder);

        TheatreEntity theatre =
                theatreService.getTheatreById(theatreId);

        String normalizedName = name.trim();

        if (screenJpaRepository.existsByTheatre_IdAndNameIgnoreCase(
                theatreId,
                normalizedName
        )) {
            throw new IllegalArgumentException(
                    "A screen with this name already exists in the theatre"
            );
        }

        ScreenEntity screen = new ScreenEntity(
                normalizedName,
                screenType,
                theatre,
                displayOrder
        );

        return screenJpaRepository.save(screen);
    }

    // GET SCREEN BY ID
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

    // GET SCREENS BY THEATRE
    @Transactional(readOnly = true)
    public List<ScreenEntity> getScreensByTheatre(UUID theatreId) {

        if (theatreId == null) {
            throw new IllegalArgumentException(
                    "TheatreId cannot be null"
            );
        }

        theatreService.getTheatreById(theatreId);

        return screenJpaRepository.findByTheatre_Id(theatreId);
    }

    // GET ALL SCREENS
    @Transactional(readOnly = true)
    public List<ScreenEntity> getAllScreens() {
        return screenJpaRepository.findAll();
    }

    // UPDATE SCREEN DETAILS
    @Transactional
    public ScreenEntity updateScreen(
            UUID screenId,
            String name,
            ScreenType screenType,
            int displayOrder
    ) {
        validateScreenDetails(name, screenType, displayOrder);

        ScreenEntity screen = getScreenById(screenId);

        String normalizedName = name.trim();
        UUID theatreId = screen.getTheatre().getId();

        boolean duplicateExists =
                screenJpaRepository
                        .existsByTheatre_IdAndNameIgnoreCaseAndIdNot(
                                theatreId,
                                normalizedName,
                                screenId
                        );

        if (duplicateExists) {
            throw new IllegalArgumentException(
                    "A screen with this name already exists in the theatre"
            );
        }

        screen.updateDetails(
                normalizedName,
                screenType,
                displayOrder
        );

        return screen;
    }

    // UPDATE SCREEN STATUS
    @Transactional
    public ScreenEntity updateScreenStatus(
            UUID screenId,
            ScreenStatus status
    ) {
        if (status == null) {
            throw new IllegalArgumentException(
                    "Screen status is required"
            );
        }

        ScreenEntity screen = getScreenById(screenId);

        screen.updateStatus(status);

        return screen;
    }

    // GET PHYSICAL SEAT COUNT
    @Transactional(readOnly = true)
    public long getTotalSeats(UUID screenId) {

        if (screenId == null) {
            throw new IllegalArgumentException(
                    "ScreenId cannot be null"
            );
        }

        return seatJpaRepository.countByScreen_Id(screenId);
    }

    private void validateScreenDetails(
            String name,
            ScreenType screenType,
            int displayOrder
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Screen name is required"
            );
        }

        if (screenType == null) {
            throw new IllegalArgumentException(
                    "Screen type is required"
            );
        }

        if (displayOrder < 0) {
            throw new IllegalArgumentException(
                    "Display order cannot be negative"
            );
        }
    }
}
