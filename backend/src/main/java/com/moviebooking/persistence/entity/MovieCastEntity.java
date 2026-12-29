package com.moviebooking.persistence.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "movie_cast")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class MovieCastEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "movie_id", nullable = false)
    private MovieEntity movie;

    @Column(nullable = false, length = 200)
    private String name;

    @Column(nullable = false, length = 100)
    private String role;

    @Column(name = "character_name", length = 200)
    private String characterName;

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    public MovieCastEntity(
            String name,
            String role,
            String characterName,
            String imageUrl,
            int displayOrder
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Cast member name cannot be empty"
            );
        }

        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException(
                    "Cast member role cannot be empty"
            );
        }

        if (displayOrder < 0) {
            throw new IllegalArgumentException(
                    "Display order cannot be negative"
            );
        }

        this.name = name.trim();
        this.role = role.trim();
        this.characterName = characterName;
        this.imageUrl = imageUrl;
        this.displayOrder = displayOrder;
    }

    public void assignMovie(MovieEntity movie) {
        // Null is allowed when unlinking a cast member.
        this.movie = movie;
    }
}