
package com.moviebooking.persistence.entity;

import com.moviebooking.domain.enums.SeatType;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.util.UUID;

@Entity
@Table(
        name = "seats",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_seat_screen_number",
                        columnNames = {"screen_id", "seat_number"}
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class SeatEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "seat_number", nullable = false, length = 20)
    private String seatNumber;

    @Column(name = "seat_row", nullable = false, length = 10)
    private String row;

    @Enumerated(EnumType.STRING)
    @Column(name = "seat_type", nullable = false, length = 30)
    private SeatType seatType;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "screen_id", nullable = false)
    private ScreenEntity screen;

    public SeatEntity(
            String seatNumber,
            String row,
            SeatType seatType,
            ScreenEntity screen
    ) {
        if (seatNumber == null || seatNumber.isBlank()) {
            throw new IllegalArgumentException(
                    "Seat Number cannot be null or empty"
            );
        }

        if (row == null || row.isBlank()) {
            throw new IllegalArgumentException(
                    "Seat row cannot be null or empty"
            );
        }

        if (seatType == null) {
            throw new IllegalArgumentException(
                    "Seat type cannot be null"
            );
        }

        if (screen == null) {
            throw new IllegalArgumentException(
                    "Screen cannot be null"
            );
        }

        this.seatNumber = seatNumber.trim();
        this.row = row.trim();
        this.seatType = seatType;
        this.screen = screen;
    }
}
