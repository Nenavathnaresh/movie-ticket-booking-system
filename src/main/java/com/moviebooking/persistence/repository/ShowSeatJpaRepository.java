
package com.moviebooking.persistence.repository;

import com.moviebooking.domain.enums.ShowSeatStatus;
import com.moviebooking.persistence.entity.ShowSeatEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public interface ShowSeatJpaRepository
        extends JpaRepository<ShowSeatEntity, UUID> {

    boolean existsByShow_Id(UUID showId);

    @EntityGraph(attributePaths = {"seat"})
    List<ShowSeatEntity> findByShow_Id(UUID showId);

    @EntityGraph(attributePaths = {"seat"})
    List<ShowSeatEntity> findByShow_IdAndStatus(
            UUID showId,
            ShowSeatStatus status
    );

    List<ShowSeatEntity> findByStatusAndLockExpiryTimeLessThanEqual(
            ShowSeatStatus status,
            LocalDateTime now
    );

    void deleteByShow_Id(UUID showId);


    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT ss
    FROM ShowSeatEntity ss
    WHERE ss.id = :showSeatId
    """)
    Optional<ShowSeatEntity> findByIdForUpdate(
            @Param("showSeatId") UUID showSeatId
    );

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT ss FROM ShowSeatEntity ss
    WHERE ss.status = :status
    AND ss.lockExpiryTime <= :now
    """)
    List<ShowSeatEntity> findExpiredSeatsForUpdate(
            @Param("status") ShowSeatStatus status,
            @Param("now") LocalDateTime now
    );
}
