package com.moviebooking.persistence.entity;

import com.moviebooking.domain.enums.ScreenStatus;
import com.moviebooking.domain.enums.ScreenType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(
        name = "screens",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_screen_theatre_name",
                        columnNames = {"theatre_id", "name"}
                )
        }
)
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

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ScreenStatus status;

    @Column(name = "display_order", nullable = false)
    private int displayOrder;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "theatre_id", nullable = false)
    private TheatreEntity theatre;

    // Backward-compatible constructor
    public ScreenEntity(
            String name,
            ScreenType screenType,
            TheatreEntity theatre
    ) {
        this(name, screenType, theatre, 0);
    }

    public ScreenEntity(
            String name,
            ScreenType screenType,
            TheatreEntity theatre,
            int displayOrder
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

        if (displayOrder < 0) {
            throw new IllegalArgumentException(
                    "Display order cannot be negative"
            );
        }

        this.name = name.trim();
        this.screenType = screenType;
        this.theatre = theatre;
        this.status = ScreenStatus.ACTIVE;
        this.displayOrder = displayOrder;
    }

    public void updateDetails(
            String name,
            ScreenType screenType,
            int displayOrder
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

        if (displayOrder < 0) {
            throw new IllegalArgumentException(
                    "Display order cannot be negative"
            );
        }

        this.name = name.trim();
        this.screenType = screenType;
        this.displayOrder = displayOrder;
    }

    public void updateStatus(ScreenStatus status) {
        if (status == null) {
            throw new IllegalArgumentException(
                    "Screen status cannot be null"
            );
        }

        this.status = status;
    }
}