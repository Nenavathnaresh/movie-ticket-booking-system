
package com.moviebooking.persistence.repository;

import com.moviebooking.persistence.entity.PaymentEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Optional;
import java.util.UUID;

public interface PaymentJpaRepository
        extends JpaRepository<PaymentEntity, UUID> {

    Optional<PaymentEntity> findByBooking_Id(UUID bookingId);

    boolean existsByBooking_Id(UUID bookingId);

    @EntityGraph(attributePaths = "booking")
    Optional<PaymentEntity> findWithBookingById(UUID paymentId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
    SELECT p FROM PaymentEntity p
    WHERE p.id = :paymentId
    """)
    Optional<PaymentEntity> findByIdForUpdate(
            @Param("paymentId") UUID paymentId
    );
}
