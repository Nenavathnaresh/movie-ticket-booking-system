CREATE TABLE users (
    id UUID PRIMARY KEY,

    name VARCHAR(100) NOT NULL,

    email VARCHAR(150) NOT NULL,

    phone_number VARCHAR(20) NOT NULL
);

-- Prevent duplicate emails regardless of letter case.
CREATE UNIQUE INDEX uk_users_email_lower
    ON users (LOWER(email));