
package com.moviebooking.persistence.repository;

import com.moviebooking.persistence.entity.SeatEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SeatJpaRepository extends JpaRepository<SeatEntity, UUID> {

    List<SeatEntity> findByScreen_Id(UUID screenId);

    Optional<SeatEntity> findBySeatNumberIgnoreCaseAndScreen_Id(
            String seatNumber,
            UUID screenId
    );

    boolean existsBySeatNumberIgnoreCaseAndScreen_Id(
            String seatNumber,
            UUID screenId
    );
}
