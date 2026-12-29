CREATE TABLE show_seats (
    id UUID PRIMARY KEY,

    price NUMERIC(10, 2) NOT NULL,

    show_id UUID NOT NULL,

    seat_id UUID NOT NULL,

    status VARCHAR(20) NOT NULL,

    locked_by UUID,

    booked_by UUID,

    lock_expiry_time TIMESTAMP WITHOUT TIME ZONE,

    CONSTRAINT fk_show_seats_show
        FOREIGN KEY (show_id)
        REFERENCES shows(id),

    CONSTRAINT fk_show_seats_seat
        FOREIGN KEY (seat_id)
        REFERENCES seats(id),

    CONSTRAINT uk_show_seat
        UNIQUE (show_id, seat_id),

    CONSTRAINT chk_show_seat_price
        CHECK (price > 0),

    CONSTRAINT chk_show_seat_status
        CHECK (status IN ('AVAILABLE', 'LOCKED', 'BOOKED'))
);

CREATE INDEX idx_show_seats_show_id
    ON show_seats(show_id);

CREATE INDEX idx_show_seats_seat_id
    ON show_seats(seat_id);

CREATE INDEX idx_show_seats_status_expiry
    ON show_seats(status, lock_expiry_time);