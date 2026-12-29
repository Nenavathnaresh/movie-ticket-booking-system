
package com.moviebooking.persistence.repository;

import com.moviebooking.persistence.entity.ScreenEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ScreenJpaRepository
        extends JpaRepository<ScreenEntity, UUID> {

    @EntityGraph(attributePaths = {"theatre"})
    @Override
    Optional<ScreenEntity> findById(UUID screenId);

    @EntityGraph(attributePaths = {"theatre"})
    List<ScreenEntity> findByTheatre_Id(UUID theatreId);

    long countByTheatre_Id(UUID theatreId);

    @EntityGraph(attributePaths = {"theatre"})
    @Override
    List<ScreenEntity> findAll();

    boolean existsByTheatre_IdAndNameIgnoreCase(
            UUID theatreId,
            String name
    );

    boolean existsByTheatre_IdAndNameIgnoreCaseAndIdNot(
            UUID theatreId,
            String name,
            UUID screenId
    );

}
