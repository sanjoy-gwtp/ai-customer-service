#!/bin/bash

# Database connection details
DB_HOST="localhost"
DB_PORT="54321"
DB_NAME="mydb"
DB_USER="admin"
DB_PASSWORD="admin123"

# Migration SQL file
MIGRATION_FILE="src/main/resources/db/migration/V1__Initial_schema.sql"

# Check if docker is available and database is running
if ! docker ps | grep -q ai-customer-service-db; then
    echo "Database container not running. Starting with docker-compose..."
    docker-compose up -d
    echo "Waiting for database to be ready..."
    sleep 5
fi

# Export password for psql
export PGPASSWORD=$DB_PASSWORD

# Check if psql is available
if command -v psql &> /dev/null; then
    echo "Running migration SQL..."
    psql -h $DB_HOST -p $DB_PORT -U $DB_USER -d $DB_NAME -f $MIGRATION_FILE
    echo "Migration completed!"
else
    echo "psql not found. Using docker to run migration..."
    docker exec -i ai-customer-service-db psql -U $DB_USER -d $DB_NAME < $MIGRATION_FILE
    echo "Migration completed!"
fi

# Check tables
echo ""
echo "Checking created tables:"
if command -v psql &> /dev/null; then
    psql -h $DB_HOST -p $DB_PORT -U $DB_USER -d $DB_NAME -c "\dt"
else
    docker exec ai-customer-service-db psql -U $DB_USER -d $DB_NAME -c "\dt"
fi
