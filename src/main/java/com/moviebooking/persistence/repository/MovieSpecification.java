
package com.moviebooking.persistence.repository;

import com.moviebooking.persistence.entity.MovieEntity;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class MovieSpecification {

    private MovieSpecification() {
    }

    public static Specification<MovieEntity> searchMovies(
            String title,
            String language,
            String genre,
            Integer minDuration,
            Integer maxDuration
    ) {

        return (root, query, builder) -> {

            Predicate predicates = builder.conjunction();

            if (title != null && !title.isBlank()) {
                predicates = builder.and(
                        predicates,
                        builder.like(
                                builder.lower(root.get("title")),
                                "%" + title.trim().toLowerCase(Locale.ROOT) + "%"
                        )
                );
            }

            if (language != null && !language.isBlank()) {
                predicates = builder.and(
                        predicates,
                        builder.equal(
                                builder.lower(root.get("language")),
                                language.trim().toLowerCase(Locale.ROOT)
                        )
                );
            }

            if (genre != null && !genre.isBlank()) {
                predicates = builder.and(
                        predicates,
                        builder.equal(
                                builder.lower(root.get("genre")),
                                genre.trim().toLowerCase(Locale.ROOT)
                        )
                );
            }

            if (minDuration != null) {
                predicates = builder.and(
                        predicates,
                        builder.greaterThanOrEqualTo(
                                root.get("durationInMinutes"),
                                minDuration
                        )
                );
            }

            if (maxDuration != null) {
                predicates = builder.and(
                        predicates,
                        builder.lessThanOrEqualTo(
                                root.get("durationInMinutes"),
                                maxDuration
                        )
                );
            }

            return predicates;
        };
    }
}
