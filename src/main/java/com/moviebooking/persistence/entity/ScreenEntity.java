
package com.moviebooking.persistence.entity;

import com.moviebooking.domain.enums.ScreenType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "screens")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class ScreenEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "screen_type", nullable = false, length = 30)
    private ScreenType screenType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "theatre_id", nullable = false)
    private TheatreEntity theatre;

    public ScreenEntity(
            String name,
            ScreenType screenType,
            TheatreEntity theatre
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Screen name cannot be null or empty"
            );
        }

        if (screenType == null) {
            throw new IllegalArgumentException(
                    "Screen type cannot be null"
            );
        }

        if (theatre == null) {
            throw new IllegalArgumentException(
                    "Theatre cannot be null"
            );
        }

        this.name = name.trim();
        this.screenType = screenType;
        this.theatre = theatre;
    }
}
