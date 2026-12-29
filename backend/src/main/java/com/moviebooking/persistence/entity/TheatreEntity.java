package com.moviebooking.persistence.entity;

import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(name = "theatres")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TheatreEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(nullable = false, length = 100)
    private String city;

    @Column(nullable = false, length = 300)
    private String address;

    @Column(name = "image_url", columnDefinition = "TEXT")
    private String imageUrl;

    // Keep the old constructor for backward compatibility
    public TheatreEntity(String name, String city, String address) {
        this(name, city, address, null);
    }

    public TheatreEntity(
            String name,
            String city,
            String address,
            String imageUrl
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Theatre name cannot be null or empty"
            );
        }

        if (city == null || city.isBlank()) {
            throw new IllegalArgumentException(
                    "Theatre city cannot be null or empty"
            );
        }

        if (address == null || address.isBlank()) {
            throw new IllegalArgumentException(
                    "Theatre address cannot be null or empty"
            );
        }

        this.name = name.trim();
        this.city = city.trim();
        this.address = address.trim();
        this.imageUrl = imageUrl;
    }
}