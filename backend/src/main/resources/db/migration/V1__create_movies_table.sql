
CREATE TABLE movies (
    id UUID PRIMARY KEY,

    title VARCHAR(200) NOT NULL,

    duration_in_minutes INTEGER NOT NULL,

    language VARCHAR(50) NOT NULL,

    genre VARCHAR(80) NOT NULL,

    CONSTRAINT chk_movies_duration
        CHECK (duration_in_minutes > 0)
);
