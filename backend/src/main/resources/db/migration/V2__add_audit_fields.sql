-- V2__add_audit_fields.sql
-- Add audit tracking fields to tables

ALTER TABLE users ADD COLUMN IF NOT EXISTS created_by VARCHAR(255);
ALTER TABLE users ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE shelters ADD COLUMN IF NOT EXISTS created_by VARCHAR(255);
ALTER TABLE shelters ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE pets ADD COLUMN IF NOT EXISTS created_by VARCHAR(255);
ALTER TABLE pets ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE applications ADD COLUMN IF NOT EXISTS created_by VARCHAR(255);
ALTER TABLE applications ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

ALTER TABLE background_checks ADD COLUMN IF NOT EXISTS created_by VARCHAR(255);
ALTER TABLE background_checks ADD COLUMN IF NOT EXISTS updated_by VARCHAR(255);

-- Add version tracking for optimistic locking
ALTER TABLE users ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;
ALTER TABLE shelters ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;
ALTER TABLE pets ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;
ALTER TABLE applications ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;
ALTER TABLE background_checks ADD COLUMN IF NOT EXISTS version BIGINT DEFAULT 0;

-- Add soft delete support
ALTER TABLE users ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;
ALTER TABLE shelters ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;
ALTER TABLE pets ADD COLUMN IF NOT EXISTS deleted_at TIMESTAMP;

-- Create index for soft deletes
CREATE INDEX IF NOT EXISTS idx_users_deleted_at ON users(deleted_at);
CREATE INDEX IF NOT EXISTS idx_shelters_deleted_at ON shelters(deleted_at);
CREATE INDEX IF NOT EXISTS idx_pets_deleted_at ON pets(deleted_at);
