CREATE TABLE shows (
    id UUID PRIMARY KEY,

    movie_id UUID NOT NULL,

    screen_id UUID NOT NULL,

    start_time TIMESTAMP WITHOUT TIME ZONE NOT NULL,

    end_time TIMESTAMP WITHOUT TIME ZONE NOT NULL,

    CONSTRAINT fk_shows_movie
        FOREIGN KEY (movie_id)
        REFERENCES movies(id),

    CONSTRAINT fk_shows_screen
        FOREIGN KEY (screen_id)
        REFERENCES screens(id),

    CONSTRAINT chk_shows_time
        CHECK (end_time > start_time)
);

CREATE INDEX idx_shows_movie_id
    ON shows(movie_id);

CREATE INDEX idx_shows_screen_id
    ON shows(screen_id);

CREATE INDEX idx_shows_start_time
    ON shows(start_time);