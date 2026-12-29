
package com.moviebooking.persistence.entity;

import com.moviebooking.domain.enums.BookingStatus;
import com.moviebooking.domain.enums.TicketStatus;
import jakarta.persistence.*;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(
        name = "tickets",
        uniqueConstraints = {
                @UniqueConstraint(
                        name = "uk_ticket_booking",
                        columnNames = "booking_id"
                )
        }
)
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TicketEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @OneToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "booking_id", nullable = false)
    private BookingEntity booking;

    @Column(name = "ticket_number", nullable = false, length = 36)
    private String ticketNumber;

    @Column(name = "generated_at", nullable = false)
    private LocalDateTime generatedAt;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private TicketStatus status;

    public TicketEntity(BookingEntity booking) {

        if (booking == null) {
            throw new IllegalArgumentException(
                    "Booking can't be null"
            );
        }

        if (booking.getStatus() != BookingStatus.CONFIRMED) {
            throw new IllegalStateException(
                    "Ticket can only be generated for confirmed bookings"
            );
        }

        this.booking = booking;
        this.ticketNumber = generateTicketNumber();
        this.generatedAt = LocalDateTime.now();
        this.status = TicketStatus.ACTIVE;
    }

    private String generateTicketNumber() {
        return "TKT-" + UUID.randomUUID()
                .toString()
                .replace("-", "")
                .toUpperCase();
    }

    public void cancelTicket() {

        if (status == TicketStatus.CANCELLED) {
            throw new IllegalStateException(
                    "Ticket is already cancelled"
            );
        }

        this.status = TicketStatus.CANCELLED;
    }
}
