CREATE TABLE tickets (
    id UUID PRIMARY KEY,

    booking_id UUID NOT NULL,

    ticket_number VARCHAR(36) NOT NULL,

    generated_at TIMESTAMP WITHOUT TIME ZONE NOT NULL,

    status VARCHAR(20) NOT NULL,

    CONSTRAINT fk_tickets_booking
        FOREIGN KEY (booking_id)
        REFERENCES bookings(id),

    CONSTRAINT uk_ticket_booking
        UNIQUE (booking_id),

    CONSTRAINT chk_ticket_status
        CHECK (status IN ('ACTIVE', 'CANCELLED'))
);

CREATE UNIQUE INDEX uk_ticket_number_lower
    ON tickets (LOWER(ticket_number));

CREATE INDEX idx_tickets_generated_at
    ON tickets(generated_at);