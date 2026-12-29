
package com.moviebooking.persistence.repository;

import com.moviebooking.persistence.entity.TheatreEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface TheatreJpaRepository
        extends JpaRepository<TheatreEntity, UUID> {

    Optional<TheatreEntity> findByNameIgnoreCase(String name);

    List<TheatreEntity> findByCityIgnoreCase(String city);
}
