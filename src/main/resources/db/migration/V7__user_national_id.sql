-- Add a unique, 16-digit national ID to user accounts (required at registration).
ALTER TABLE users ADD COLUMN national_id VARCHAR(16);

-- Backfill any pre-existing users with a synthetic, unique 16-digit value
-- derived from their id so the NOT NULL + UNIQUE constraints can be applied.
UPDATE users SET national_id = LPAD(id::TEXT, 16, '0') WHERE national_id IS NULL;

ALTER TABLE users ALTER COLUMN national_id SET NOT NULL;
ALTER TABLE users ADD CONSTRAINT uq_users_national_id UNIQUE (national_id);
