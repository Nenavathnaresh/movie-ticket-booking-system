package com.moviebooking.persistence.repository;

import com.moviebooking.persistence.entity.SeatEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SeatJpaRepository
        extends JpaRepository<SeatEntity, UUID> {

    @EntityGraph(attributePaths = {"screen"})
    List<SeatEntity> findByScreen_Id(UUID screenId);

    @EntityGraph(attributePaths = {"screen"})
    Optional<SeatEntity> findBySeatNumberIgnoreCaseAndScreen_Id(
            String seatNumber,
            UUID screenId
    );

    boolean existsBySeatNumberIgnoreCaseAndScreen_Id(
            String seatNumber,
            UUID screenId
    );

    long countByScreen_Id(UUID screenId);

    @EntityGraph(attributePaths = {"screen"})
    @Override
    List<SeatEntity> findAll();
}