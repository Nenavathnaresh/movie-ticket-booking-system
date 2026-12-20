ALTER TABLE show_seats
    ADD CONSTRAINT fk_show_seats_locked_by
    FOREIGN KEY (locked_by)
    REFERENCES users(id);

ALTER TABLE show_seats
    ADD CONSTRAINT fk_show_seats_booked_by
    FOREIGN KEY (booked_by)
    REFERENCES users(id);