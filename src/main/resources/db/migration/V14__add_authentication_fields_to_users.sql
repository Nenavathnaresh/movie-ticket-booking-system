
-- Add password hash.
-- Nullable temporarily to preserve existing user records.
ALTER TABLE users
ADD COLUMN password_hash VARCHAR(255);

-- Add user role. Existing users become CUSTOMER.
ALTER TABLE users
ADD COLUMN role VARCHAR(20) NOT NULL DEFAULT 'CUSTOMER';

-- Restrict supported roles.
ALTER TABLE users
ADD CONSTRAINT chk_users_role
CHECK (role IN ('CUSTOMER', 'ADMIN'));
