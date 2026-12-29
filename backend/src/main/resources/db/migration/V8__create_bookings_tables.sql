CREATE TABLE bookings (
    id UUID PRIMARY KEY,

    user_id UUID NOT NULL,

    show_id UUID NOT NULL,

    total_amount NUMERIC(10, 2) NOT NULL,

    booking_time TIMESTAMP WITHOUT TIME ZONE NOT NULL,

    status VARCHAR(20) NOT NULL,

    CONSTRAINT fk_bookings_user
        FOREIGN KEY (user_id)
        REFERENCES users(id),

    CONSTRAINT fk_bookings_show
        FOREIGN KEY (show_id)
        REFERENCES shows(id),

    CONSTRAINT chk_booking_amount
        CHECK (total_amount > 0),

    CONSTRAINT chk_booking_status
        CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'FAILED'))
);

CREATE INDEX idx_bookings_user_id
    ON bookings(user_id);

CREATE INDEX idx_bookings_show_id
    ON bookings(show_id);

CREATE INDEX idx_bookings_booking_time
    ON bookings(booking_time);


CREATE TABLE booking_show_seats (
    booking_id UUID NOT NULL,

    show_seat_id UUID NOT NULL,

    seat_order INTEGER NOT NULL,

    CONSTRAINT fk_booking_show_seats_booking
        FOREIGN KEY (booking_id)
        REFERENCES bookings(id),

    CONSTRAINT fk_booking_show_seats_show_seat
        FOREIGN KEY (show_seat_id)
        REFERENCES show_seats(id),

    CONSTRAINT uk_booking_show_seat
        UNIQUE (booking_id, show_seat_id),

    CONSTRAINT pk_booking_show_seats
        PRIMARY KEY (booking_id, seat_order),

    CONSTRAINT chk_booking_seat_order
        CHECK (seat_order >= 0)
);

CREATE INDEX idx_booking_show_seats_show_seat_id
    ON booking_show_seats(show_seat_id);