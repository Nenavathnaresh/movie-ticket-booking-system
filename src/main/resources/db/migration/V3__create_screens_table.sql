CREATE TABLE screens (
    id UUID PRIMARY KEY,

    name VARCHAR(100) NOT NULL,

    screen_type VARCHAR(30) NOT NULL,

    theatre_id UUID NOT NULL,

    CONSTRAINT fk_screens_theatre
        FOREIGN KEY (theatre_id)
        REFERENCES theatres(id)
);

CREATE INDEX idx_screens_theatre_id
    ON screens(theatre_id);