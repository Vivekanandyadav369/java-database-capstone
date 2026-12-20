
#!/usr/bin/env bash
set -Eeuo pipefail

# MySQL configuration
DB_NAME="${MYSQL_DATABASE:-cms}"
DB_HOST="${MYSQL_HOST:-127.0.0.1}"
DB_PORT="${MYSQL_PORT:-3307}"
DB_USER="${MYSQL_USER:-root}"

# Project directories
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../../.." && pwd)"

SCHEMA_FILE="$PROJECT_ROOT/database/mysql/schema/${DB_NAME}_schema.sql"
DATA_FILE="$PROJECT_ROOT/database/mysql/data/${DB_NAME}_data.sql"

# Verify backup files
if [[ ! -f "$SCHEMA_FILE" ]]; then
    echo "Error: Schema file not found: $SCHEMA_FILE"
    exit 1
fi

if [[ ! -f "$DATA_FILE" ]]; then
    echo "Error: Data file not found: $DATA_FILE"
    exit 1
fi

echo "WARNING: Importing will replace existing table structures."
read -r -p "Continue? Type YES to proceed: " CONFIRM

if [[ "$CONFIRM" != "YES" ]]; then
    echo "Import cancelled."
    exit 0
fi

echo "Importing database schema..."

mysql \
    -h "$DB_HOST" \
    -P "$DB_PORT" \
    -u "$DB_USER" \
    -p < "$SCHEMA_FILE"

echo "Importing database data..."

mysql \
    -h "$DB_HOST" \
    -P "$DB_PORT" \
    -u "$DB_USER" \
    -p \
    "$DB_NAME" < "$DATA_FILE"
echo "MySQL import completed successfully!"
