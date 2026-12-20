
#!/usr/bin/env bash
set -euo pipefail

if [[ $# -ne 1 ]]; then
    echo "Usage: bash restore_mongodb.sh <backup_directory>"
    exit 1
fi

BACKUP_DIR="$1"
DATABASE_DIR="$BACKUP_DIR/cms"

if [[ ! -d "$DATABASE_DIR" ]]; then
    echo "Error: CMS backup directory not found: $DATABASE_DIR"
    exit 1
fi

echo "WARNING: Existing CMS collections may be replaced."
read -r -p "Continue? (yes/no): " CONFIRM

if [[ "$CONFIRM" != "yes" ]]; then
    echo "Restore cancelled."
    exit 0
fi

echo "Restoring MongoDB database..."

mongorestore \
    --uri="mongodb://localhost:27017" \
    --db=cms \
    --drop \
    "$DATABASE_DIR"

echo "MongoDB restore completed successfully!"
