
package com.moviebooking.persistence.specification;

import com.moviebooking.domain.enums.MovieStatus;
import com.moviebooking.persistence.entity.MovieEntity;
import jakarta.persistence.criteria.Predicate;
import jakarta.persistence.criteria.Root;
import jakarta.persistence.criteria.SetJoin;
import jakarta.persistence.criteria.Subquery;
import org.springframework.data.jpa.domain.Specification;

import java.util.Locale;

public class MovieSpecification {

    private MovieSpecification() {
    }

    public static Specification<MovieEntity> searchMovies(
            String title,
            String language,
            String genre,
            MovieStatus status,
            Boolean featured,
            Integer minDuration,
            Integer maxDuration
    ) {

        return (root, query, builder) -> {

            Predicate predicates = builder.conjunction();

            // 1. Search by movie title
            if (title != null && !title.isBlank()) {
                predicates = builder.and(
                        predicates,
                        builder.like(
                                builder.lower(root.get("title")),
                                "%" + title.trim().toLowerCase(Locale.ROOT) + "%"
                        )
                );
            }

            // 2. Filter by language
            if (language != null && !language.isBlank()) {
                predicates = builder.and(
                        predicates,
                        builder.equal(
                                builder.lower(root.get("language")),
                                language.trim().toLowerCase(Locale.ROOT)
                        )
                );
            }

            // 3. Filter by genre using movie_genres collection
            if (genre != null && !genre.isBlank()) {

                Subquery<Integer> genreSubquery =
                        query.subquery(Integer.class);

                Root<MovieEntity> correlatedRoot =
                        genreSubquery.correlate(root);

                SetJoin<MovieEntity, String> genreJoin =
                        correlatedRoot.joinSet("genres");

                genreSubquery
                        .select(builder.literal(1))
                        .where(
                                builder.equal(
                                        builder.lower(genreJoin),
                                        genre.trim().toLowerCase(Locale.ROOT)
                                )
                        );

                predicates = builder.and(
                        predicates,
                        builder.exists(genreSubquery)
                );
            }

            // 4. Filter by movie status
            if (status != null) {
                predicates = builder.and(
                        predicates,
                        builder.equal(root.get("status"), status)
                );
            }

            // 5. Filter by featured flag
            if (featured != null) {
                predicates = builder.and(
                        predicates,
                        builder.equal(root.get("featured"), featured)
                );
            }

            // 6. Minimum duration
            if (minDuration != null) {
                predicates = builder.and(
                        predicates,
                        builder.greaterThanOrEqualTo(
                                root.get("durationInMinutes"),
                                minDuration
                        )
                );
            }

            // 7. Maximum duration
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
