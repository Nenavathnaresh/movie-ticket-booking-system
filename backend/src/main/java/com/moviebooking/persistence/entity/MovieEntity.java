
package com.moviebooking.persistence.entity;

import com.moviebooking.domain.enums.MovieStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "movies")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MovieEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 200)
    private String title;

    @Column(name = "duration_in_minutes", nullable = false)
    private int durationInMinutes;

    @Column(nullable = false, length = 50)
    private String language;

    /*
     * Legacy column retained temporarily for compatibility
     * with existing database records and backend code.
     *
     * New application logic should use genres.
     */
    @Column(columnDefinition = "TEXT")
    private String subtitle;

    @Column(nullable = false, length = 80)
    private String genre;

    @Column(precision = 3, scale = 1)
    private BigDecimal rating;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MovieStatus status = MovieStatus.NOW_SHOWING;

    @Column(nullable = false)
    private boolean featured = false;

    @Column(name = "poster_url", columnDefinition = "TEXT")
    private String posterUrl;

    @Column(name = "backdrop_url", columnDefinition = "TEXT")
    private String backdropUrl;

    @Column(name = "release_year")
    private Integer releaseYear;

    @Column(columnDefinition = "TEXT")
    private String overview;

    @Column(length = 200)
    private String director;

    @Column(length = 200)
    private String producer;

    @ElementCollection(fetch = FetchType.LAZY)
    @CollectionTable(
            name = "movie_genres",
            joinColumns = @JoinColumn(name = "movie_id")
    )
    @Column(name = "genre", nullable = false, length = 80)
    private Set<String> genres = new LinkedHashSet<>();

    @OneToMany(
            mappedBy = "movie",
            cascade = CascadeType.ALL,
            orphanRemoval = true
    )
    @OrderBy("displayOrder ASC")
    private List<MovieCastEntity> cast = new ArrayList<>();

    /*
     * Existing constructor.
     * Keeps older movie creation code working.
     */
    public MovieEntity(
            String title,
            int durationInMinutes,
            String language,
            String genre
    ) {
        validateBasicDetails(
                title,
                durationInMinutes,
                language
        );

        if (genre == null || genre.isBlank()) {
            throw new IllegalArgumentException(
                    "Movie genre cannot be empty"
            );
        }

        this.title = title.trim();
        this.durationInMinutes = durationInMinutes;
        this.language = language.trim();
        this.genre = genre.trim();

        this.genres.add(genre.trim());
    }

    /*
     * Constructor for complete movie information.
     */
    public MovieEntity(
            String title,
            String subtitle,
            int durationInMinutes,
            String language,
            Set<String> genres,
            BigDecimal rating,
            String posterUrl,
            String backdropUrl,
            Integer releaseYear,
            String overview,
            String director,
            String producer,
            List<MovieCastEntity> cast
    ) {
        validateBasicDetails(
                title,
                durationInMinutes,
                language
        );

        if (genres == null || genres.isEmpty()) {
            throw new IllegalArgumentException(
                    "Movie must have at least one genre"
            );
        }

        validateRating(rating);
        validateReleaseYear(releaseYear);

        this.title = title.trim();
        this.subtitle = subtitle == null || subtitle.isBlank()
                ? null
                : subtitle.trim();
        this.durationInMinutes = durationInMinutes;
        this.language = language.trim();

        this.genres = new LinkedHashSet<>();

        for (String value : genres) {
            if (value == null || value.isBlank()) {
                throw new IllegalArgumentException(
                        "Movie genre cannot be empty"
                );
            }

            this.genres.add(value.trim());
        }

        if (this.genres.isEmpty()) {
            throw new IllegalArgumentException(
                    "Movie must have at least one genre"
            );
        }

        // Keep the legacy column within its existing VARCHAR(80) limit.
        this.genre = this.genres.iterator().next();

        this.rating = rating;
        this.posterUrl = posterUrl;
        this.backdropUrl = backdropUrl;
        this.releaseYear = releaseYear;
        this.overview = overview;
        this.director = director;
        this.producer = producer;

        if (cast != null) {
            for (MovieCastEntity member : cast) {
                addCastMember(member);
            }
        }
    }

    private void validateBasicDetails(
            String title,
            int durationInMinutes,
            String language
    ) {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException(
                    "Movie title cannot be empty"
            );
        }

        if (durationInMinutes <= 0) {
            throw new IllegalArgumentException(
                    "Movie duration must be greater than zero"
            );
        }

        if (language == null || language.isBlank()) {
            throw new IllegalArgumentException(
                    "Movie language cannot be empty"
            );
        }
    }

    private void validateRating(BigDecimal rating) {
        if (rating != null &&
                (rating.compareTo(BigDecimal.ZERO) < 0 ||
                        rating.compareTo(BigDecimal.TEN) > 0)) {
            throw new IllegalArgumentException(
                    "Movie rating must be between 0 and 10"
            );
        }
    }

    private void validateReleaseYear(Integer releaseYear) {
        if (releaseYear != null && releaseYear <= 0) {
            throw new IllegalArgumentException(
                    "Release year must be greater than zero"
            );
        }
    }

    public void addCastMember(MovieCastEntity member) {
        if (member == null) {
            throw new IllegalArgumentException(
                    "Cast member cannot be null"
            );
        }

        member.assignMovie(this);
        this.cast.add(member);
    }

    public void removeCastMember(MovieCastEntity member) {
        if (member != null && this.cast.remove(member)) {
            member.assignMovie(null);
        }
    }

    public void updateStatus(MovieStatus status) {
        if (status == null) {
            throw new IllegalArgumentException(
                    "Movie status cannot be null"
            );
        }

        this.status = status;
    }

    public void updateFeatured(boolean featured) {
        this.featured = featured;
    }
}
