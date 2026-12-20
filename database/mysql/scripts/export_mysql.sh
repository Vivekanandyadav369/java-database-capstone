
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

SCHEMA_DIR="$PROJECT_ROOT/database/mysql/schema"
DATA_DIR="$PROJECT_ROOT/database/mysql/data"

SCHEMA_FILE="$SCHEMA_DIR/${DB_NAME}_schema.sql"
DATA_FILE="$DATA_DIR/${DB_NAME}_data.sql"

mkdir -p "$SCHEMA_DIR" "$DATA_DIR"

echo "Exporting MySQL database: $DB_NAME"

# Export database structure
echo "Exporting schema..."

mysqldump \
    -h "$DB_HOST" \
    -P "$DB_PORT" \
    -u "$DB_USER" \
    -p \
    --databases "$DB_NAME" \
    --no-data \
    --routines \
    --triggers \
    --events \
    --skip-comments \
    --set-gtid-purged=OFF \
    > "$SCHEMA_FILE"

# Export database records
echo "Exporting data..."

mysqldump \
    -h "$DB_HOST" \
    -P "$DB_PORT" \
    -u "$DB_USER" \
    -p \
    --no-create-info \
    --complete-insert \
    --skip-triggers \
    --skip-add-locks \
    --single-transaction \
    --skip-comments \
    --set-gtid-purged=OFF \
    "$DB_NAME" > "$DATA_FILE"

echo "MySQL export completed!"
echo "Schema: $SCHEMA_FILE"
echo "Data:   $DATA_FILE"
