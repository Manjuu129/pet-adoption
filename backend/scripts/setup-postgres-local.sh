#!/bin/bash
# scripts/setup-postgres-local.sh
# Local PostgreSQL setup script

set -e

echo "Setting up PostgreSQL for Pet Adoption Backend..."

# Check if psql is installed
if ! command -v psql &> /dev/null; then
    echo "Error: PostgreSQL is not installed. Please install PostgreSQL first."
    exit 1
fi

# Create databases and users
echo "Creating databases and users..."
psql -U postgres -f scripts/01-create-databases.sql

echo "PostgreSQL setup complete!"
echo ""
echo "Database Credentials:"
echo "Development: petadopt_user_dev / petadopt_password_dev @ petadopt_db_dev"
echo "Production: petadopt_user_prod / petadopt_password_prod @ petadopt_db_prod"
echo "Testing: petadopt_user_test / petadopt_password_test @ petadopt_db_test"
echo "Default: petadopt_user / petadopt_password @ petadopt_db"
