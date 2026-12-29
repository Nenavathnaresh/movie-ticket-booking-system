ALTER TABLE show_seats
ADD CONSTRAINT chk_show_seat_state_consistency
CHECK (
    (
        status = 'AVAILABLE'
        AND locked_by IS NULL
        AND booked_by IS NULL
        AND lock_expiry_time IS NULL
    )
    OR
    (
        status = 'LOCKED'
        AND locked_by IS NOT NULL
        AND booked_by IS NULL
        AND lock_expiry_time IS NOT NULL
    )
    OR
    (
        status = 'BOOKED'
        AND locked_by IS NULL
        AND booked_by IS NOT NULL
        AND lock_expiry_time IS NULL
    )
);