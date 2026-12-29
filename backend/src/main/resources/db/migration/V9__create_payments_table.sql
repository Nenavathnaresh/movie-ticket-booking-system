CREATE TABLE payments (
    id UUID PRIMARY KEY,

    booking_id UUID NOT NULL,

    amount NUMERIC(10, 2) NOT NULL,

    payment_method VARCHAR(30) NOT NULL,

    payment_status VARCHAR(20) NOT NULL,

    transaction_id VARCHAR(150),

    payment_time TIMESTAMP WITHOUT TIME ZONE NOT NULL,

    CONSTRAINT fk_payments_booking
        FOREIGN KEY (booking_id)
        REFERENCES bookings(id),

    CONSTRAINT uk_payment_booking
        UNIQUE (booking_id),

    CONSTRAINT uk_payment_transaction
        UNIQUE (transaction_id),

    CONSTRAINT chk_payment_amount
        CHECK (amount > 0),

    CONSTRAINT chk_payment_status
        CHECK (
            payment_status IN (
                'INITIATED',
                'SUCCESS',
                'FAILED',
                'REFUNDED'
            )
        )
);

CREATE INDEX idx_payments_payment_time
    ON payments(payment_time);