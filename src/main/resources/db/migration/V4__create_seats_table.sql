CREATE TABLE seats (
    id UUID PRIMARY KEY,

    seat_number VARCHAR(20) NOT NULL,

    seat_row VARCHAR(10) NOT NULL,

    seat_type VARCHAR(30) NOT NULL,

    screen_id UUID NOT NULL,

    CONSTRAINT fk_seats_screen
        FOREIGN KEY (screen_id)
        REFERENCES screens(id)
);

CREATE UNIQUE INDEX uk_seat_screen_number
    ON seats (screen_id, LOWER(seat_number));