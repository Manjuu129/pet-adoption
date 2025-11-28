-- V3__add_performance_indexes.sql
-- Add additional indexes for query performance optimization

-- User queries optimization
CREATE INDEX IF NOT EXISTS idx_users_role ON users(role);
CREATE INDEX IF NOT EXISTS idx_users_is_active ON users(is_active);
CREATE INDEX IF NOT EXISTS idx_users_email_verified ON users(email_verified);

-- Pet queries optimization
CREATE INDEX IF NOT EXISTS idx_pets_created_at ON pets(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_pets_species ON pets(species);
CREATE INDEX IF NOT EXISTS idx_pets_breed ON pets(breed);
CREATE INDEX IF NOT EXISTS idx_pets_gender ON pets(gender);

-- Application queries optimization
CREATE INDEX IF NOT EXISTS idx_applications_created_at ON applications(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_applications_status_user_id ON applications(status, user_id);
CREATE INDEX IF NOT EXISTS idx_applications_status_pet_id ON applications(status, pet_id);

-- Chat queries optimization
CREATE INDEX IF NOT EXISTS idx_chat_messages_created_at ON chat_messages(created_at DESC);
CREATE INDEX IF NOT EXISTS idx_chat_messages_is_read ON chat_messages(is_read);

-- Shelter queries optimization
CREATE INDEX IF NOT EXISTS idx_shelters_user_id ON shelters(user_id);

-- Background check queries optimization
CREATE INDEX IF NOT EXISTS idx_background_checks_status ON background_checks(status);
CREATE INDEX IF NOT EXISTS idx_background_checks_created_at ON background_checks(created_at DESC);

-- Health record queries optimization
CREATE INDEX IF NOT EXISTS idx_health_records_created_at ON health_records(created_at DESC);
