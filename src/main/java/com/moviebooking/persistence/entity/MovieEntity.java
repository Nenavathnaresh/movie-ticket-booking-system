
package com.moviebooking.persistence.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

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

    @Column(nullable = false, length = 80)
    private String genre;

    public MovieEntity(
            String title,
            int durationInMinutes,
            String language,
            String genre
    ) {

        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Movie title cannot be null or empty"
            );
        }

        if (durationInMinutes <= 0) {
            throw new IllegalArgumentException(
                    "Movie duration must be greater than zero"
            );
        }

        if (language == null || language.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Movie language cannot be null or empty"
            );
        }

        if (genre == null || genre.trim().isEmpty()) {
            throw new IllegalArgumentException(
                    "Movie genre cannot be null or empty"
            );
        }

        this.title = title.trim();
        this.durationInMinutes = durationInMinutes;
        this.language = language.trim();
        this.genre = genre.trim();
    }
}
