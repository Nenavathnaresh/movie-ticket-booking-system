package com.moviebooking.persistence.repository;

import com.moviebooking.persistence.entity.ShowEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ShowJpaRepository extends JpaRepository<ShowEntity, UUID> {

    @Query("""
        SELECT CASE WHEN COUNT(s) > 0 THEN true ELSE false END
        FROM ShowEntity s
        WHERE s.screen.id = :screenId
        AND s.startTime < :newEndTime
        AND s.endTime > :newStartTime
        """)
    boolean existsOverlappingShow(
            @Param("screenId") UUID screenId,
            @Param("newStartTime") LocalDateTime newStartTime,
            @Param("newEndTime") LocalDateTime newEndTime
    );

    @EntityGraph(attributePaths = {
            "movie",
            "screen",
            "screen.theatre"
    })
    @Query("""
        SELECT s FROM ShowEntity s
        WHERE (:movieTitle IS NULL OR LOWER(s.movie.title) = LOWER(:movieTitle))
        AND (:city IS NULL OR LOWER(s.screen.theatre.city) = LOWER(:city))
        AND (:startOfDay IS NULL OR s.startTime >= :startOfDay)
        AND (:endOfDay IS NULL OR s.startTime < :endOfDay)
        """)
    List<ShowEntity> searchShows(
            @Param("movieTitle") String movieTitle,
            @Param("city") String city,
            @Param("startOfDay") LocalDateTime startOfDay,
            @Param("endOfDay") LocalDateTime endOfDay
    );

    @EntityGraph(attributePaths = {
            "movie",
            "screen",
            "screen.theatre"
    })
    @Query("SELECT s FROM ShowEntity s WHERE s.id = :showId")
    Optional<ShowEntity> findWithDetailsById(@Param("showId") UUID showId);
}