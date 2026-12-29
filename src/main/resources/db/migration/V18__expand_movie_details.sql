
-- =====================================================
-- 1. Add new columns to existing movies table
-- =====================================================

ALTER TABLE movies
    ADD COLUMN rating NUMERIC(3,1),
    ADD COLUMN poster_url TEXT,
    ADD COLUMN backdrop_url TEXT,
    ADD COLUMN release_year INTEGER,
    ADD COLUMN overview TEXT,
    ADD COLUMN director VARCHAR(200),
    ADD COLUMN producer VARCHAR(200);

-- Rating must be between 0 and 10.
ALTER TABLE movies
    ADD CONSTRAINT chk_movies_rating
    CHECK (rating IS NULL OR (rating >= 0 AND rating <= 10));

-- Release year must be positive.
ALTER TABLE movies
    ADD CONSTRAINT chk_movies_release_year
    CHECK (release_year IS NULL OR release_year > 0);


-- =====================================================
-- 2. Create movie_genres table
-- =====================================================

CREATE TABLE movie_genres (
    movie_id UUID NOT NULL,
    genre VARCHAR(80) NOT NULL,

    CONSTRAINT fk_movie_genres_movie
        FOREIGN KEY (movie_id)
        REFERENCES movies(id)
        ON DELETE CASCADE,

    CONSTRAINT pk_movie_genres
        PRIMARY KEY (movie_id, genre)
);

CREATE INDEX idx_movie_genres_genre
    ON movie_genres(genre);


-- =====================================================
-- 3. Create movie_cast table
-- =====================================================

CREATE TABLE movie_cast (
    id UUID PRIMARY KEY,

    movie_id UUID NOT NULL,

    name VARCHAR(200) NOT NULL,

    role VARCHAR(100) NOT NULL,

    character_name VARCHAR(200),

    image_url TEXT,

    display_order INTEGER NOT NULL DEFAULT 0,

    CONSTRAINT fk_movie_cast_movie
        FOREIGN KEY (movie_id)
        REFERENCES movies(id)
        ON DELETE CASCADE
);

CREATE INDEX idx_movie_cast_movie_id
    ON movie_cast(movie_id);


-- =====================================================
-- 4. Migrate existing single genre values
-- =====================================================

INSERT INTO movie_genres (movie_id, genre)
SELECT
    id,
    TRIM(genre)
FROM movies
WHERE genre IS NOT NULL
  AND TRIM(genre) <> ''
ON CONFLICT (movie_id, genre) DO NOTHING;
