package com.moviebooking.persistence.repository;

import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.persistence.entity.BookingEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import jakarta.persistence.LockModeType;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface BookingJpaRepository extends
        JpaRepository<BookingEntity, UUID>,
        JpaSpecificationExecutor<BookingEntity> {

    @EntityGraph(attributePaths = {
            "user",
            "show",
            "show.movie",
            "show.screen",
            "show.screen.theatre"
    })
    @Override
    Page<BookingEntity> findAll(
            Specification<BookingEntity> specification,
            Pageable pageable
    );

    @EntityGraph(attributePaths = {
            "user",
            "show",
            "show.movie",
            "show.screen",
            "show.screen.theatre"
    })
    @Override
    Optional<BookingEntity> findById(UUID bookingId);

    List<BookingEntity> findByUser_Id(UUID userId);

    long countByUser_Id(UUID userId);

    long countByUser_IdAndStatus(UUID userId, BookingStatus status);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            SELECT b FROM BookingEntity b
            WHERE b.id = :bookingId
            """)
    Optional<BookingEntity> findByIdForUpdate(
            @Param("bookingId") UUID bookingId
    );
}