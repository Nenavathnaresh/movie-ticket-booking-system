package com.moviebooking.persistence.repository;

import com.moviebooking.persistence.entity.MovieEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MovieJpaRepository extends
        JpaRepository<MovieEntity, UUID>,
        JpaSpecificationExecutor<MovieEntity> {

    @EntityGraph(attributePaths = {"genres", "cast"})
    @Query("SELECT DISTINCT m FROM MovieEntity m")
    List<MovieEntity> findAllWithDetails();

    @EntityGraph(attributePaths = {"genres", "cast"})
    @Query("SELECT DISTINCT m FROM MovieEntity m WHERE m.id = :movieId")
    Optional<MovieEntity> findByIdWithDetails(UUID movieId);

    @EntityGraph(attributePaths = {"genres", "cast"})
    @Query("SELECT DISTINCT m FROM MovieEntity m WHERE m.id IN :movieIds")
    List<MovieEntity> findAllByIdWithDetails(
            @Param("movieIds") Collection<UUID> movieIds
    );

    @EntityGraph(attributePaths = {"genres", "cast"})
    Optional<MovieEntity> findByTitleIgnoreCase(String title);
}