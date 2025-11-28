-- scripts/01-create-databases.sql
-- Create databases and users for different environments

-- Development Database
CREATE USER IF NOT EXISTS petadopt_user_dev WITH PASSWORD 'petadopt_password_dev';
CREATE DATABASE IF NOT EXISTS petadopt_db_dev OWNER petadopt_user_dev;
GRANT ALL PRIVILEGES ON DATABASE petadopt_db_dev TO petadopt_user_dev;

-- Production Database
CREATE USER IF NOT EXISTS petadopt_user_prod WITH PASSWORD 'petadopt_password_prod';
CREATE DATABASE IF NOT EXISTS petadopt_db_prod OWNER petadopt_user_prod;
GRANT ALL PRIVILEGES ON DATABASE petadopt_db_prod TO petadopt_user_prod;

-- Testing Database
CREATE USER IF NOT EXISTS petadopt_user_test WITH PASSWORD 'petadopt_password_test';
CREATE DATABASE IF NOT EXISTS petadopt_db_test OWNER petadopt_user_test;
GRANT ALL PRIVILEGES ON DATABASE petadopt_db_test TO petadopt_user_test;

-- Default Database (local development)
CREATE USER IF NOT EXISTS petadopt_user WITH PASSWORD 'petadopt_password';
CREATE DATABASE IF NOT EXISTS petadopt_db OWNER petadopt_user;
GRANT ALL PRIVILEGES ON DATABASE petadopt_db TO petadopt_user;
