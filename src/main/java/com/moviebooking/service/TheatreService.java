
package com.moviebooking.service;

import com.moviebooking.exception.ResourceNotFoundException;
import com.moviebooking.persistence.entity.TheatreEntity;
import com.moviebooking.persistence.repository.TheatreJpaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class TheatreService {

    private final TheatreJpaRepository theatreJpaRepository;

    public TheatreService(TheatreJpaRepository theatreJpaRepository) {
        if (theatreJpaRepository == null) {
            throw new IllegalArgumentException(
                    "TheatreJpaRepository cannot be null"
            );
        }

        this.theatreJpaRepository = theatreJpaRepository;
    }

    @Transactional
    public TheatreEntity addTheatre(
            String name,
            String city,
            String address
    ) {
        if (name == null || name.isBlank()
                || city == null || city.isBlank()
                || address == null || address.isBlank()) {
            throw new IllegalArgumentException(
                    "Theatre name, city and address are required"
            );
        }

        TheatreEntity theatre = new TheatreEntity(
                name.trim(),
                city.trim(),
                address.trim()
        );

        return theatreJpaRepository.save(theatre);
    }

    @Transactional(readOnly = true)
    public TheatreEntity getTheatreById(UUID theatreId) {

        if (theatreId == null) {
            throw new IllegalArgumentException(
                    "TheatreId cannot be null"
            );
        }

        return theatreJpaRepository.findById(theatreId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Theatre not found with ID: " + theatreId
                        )
                );
    }

    @Transactional(readOnly = true)
    public TheatreEntity getTheatreByName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Name cannot be null or blank"
            );
        }

        String normalizedName = name.trim();

        return theatreJpaRepository
                .findByNameIgnoreCase(normalizedName)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Theatre not found with name: " + normalizedName
                        )
                );
    }

    @Transactional(readOnly = true)
    public List<TheatreEntity> getTheatresByCity(String city) {

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException(
                    "City cannot be null or blank"
            );
        }

        return theatreJpaRepository.findByCityIgnoreCase(city.trim());
    }

    @Transactional(readOnly = true)
    public List<TheatreEntity> getAllTheatres() {
        return theatreJpaRepository.findAll();
    }
}
