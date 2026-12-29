-- Add screen operational status
ALTER TABLE screens
ADD COLUMN status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE';

-- Add display ordering for frontend
ALTER TABLE screens
ADD COLUMN display_order INTEGER NOT NULL DEFAULT 0;

-- Restrict allowed screen statuses
ALTER TABLE screens
ADD CONSTRAINT chk_screens_status
CHECK (status IN ('ACTIVE', 'INACTIVE', 'MAINTENANCE'));

-- Prevent negative display order
ALTER TABLE screens
ADD CONSTRAINT chk_screens_display_order
CHECK (display_order >= 0);

-- Prevent duplicate screen names within the same theatre
-- Case-insensitive and whitespace-normalized comparison
CREATE UNIQUE INDEX uk_screens_theatre_name
ON screens (theatre_id, LOWER(TRIM(name)));