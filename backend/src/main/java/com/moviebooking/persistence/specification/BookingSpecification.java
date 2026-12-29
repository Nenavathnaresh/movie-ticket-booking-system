package com.moviebooking.persistence.specification;

import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.persistence.entity.BookingEntity;
import org.springframework.data.jpa.domain.Specification;

import java.time.LocalDateTime;
import java.util.UUID;

public final class BookingSpecification {

    private BookingSpecification() {
    }

    public static Specification<BookingEntity> withFilters(
            UUID userId,
            BookingStatus status,
            LocalDateTime startDateTime,
            LocalDateTime endDateTime
    ) {
        return (root, query, criteriaBuilder) -> {

            var predicates = criteriaBuilder.conjunction();

            // Filter by user
            predicates = criteriaBuilder.and(
                    predicates,
                    criteriaBuilder.equal(
                            root.get("user").get("id"),
                            userId
                    )
            );

            // Optional booking status
            if (status != null) {
                predicates = criteriaBuilder.and(
                        predicates,
                        criteriaBuilder.equal(
                                root.get("status"),
                                status
                        )
                );
            }

            // Inclusive start boundary
            if (startDateTime != null) {
                predicates = criteriaBuilder.and(
                        predicates,
                        criteriaBuilder.greaterThanOrEqualTo(
                                root.get("bookingTime"),
                                startDateTime
                        )
                );
            }

            // Exclusive end boundary
            if (endDateTime != null) {
                predicates = criteriaBuilder.and(
                        predicates,
                        criteriaBuilder.lessThan(
                                root.get("bookingTime"),
                                endDateTime
                        )
                );
            }

            return predicates;
        };
    }
}