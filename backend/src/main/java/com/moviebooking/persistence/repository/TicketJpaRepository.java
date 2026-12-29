
package com.moviebooking.persistence.repository;

import com.moviebooking.persistence.entity.TicketEntity;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TicketJpaRepository
        extends JpaRepository<TicketEntity, UUID> {

    Optional<TicketEntity> findByTicketNumberIgnoreCase(
            String ticketNumber
    );

    Optional<TicketEntity> findByBooking_Id(UUID bookingId);

    boolean existsByBooking_Id(UUID bookingId);

    @EntityGraph(attributePaths = "booking")
    Optional<TicketEntity> findWithBookingById(UUID ticketId);
}
