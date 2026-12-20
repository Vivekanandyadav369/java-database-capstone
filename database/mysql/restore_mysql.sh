
#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 1 ]]; then
    echo "Usage: bash restore_mysql.sh <backup_file.sql>"
    exit 1
fi

BACKUP_FILE="$1"

if [[ ! -f "$BACKUP_FILE" ]]; then
    echo "Error: Backup file not found: $BACKUP_FILE"
    exit 1
fi

echo "WARNING: This will restore the CMS database."
read -r -p "Continue? (yes/no): " CONFIRM

if [[ "$CONFIRM" != "yes" ]]; then
    echo "Restore cancelled."
    exit 0
fi

echo "Restoring MySQL database..."

mysql \
    -h 127.0.0.1 \
    -P 3307 \
    -u root \
    -p < "$BACKUP_FILE"

echo "MySQL restore completed successfully!"
