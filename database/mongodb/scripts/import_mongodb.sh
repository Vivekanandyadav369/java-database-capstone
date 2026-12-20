
#!/usr/bin/env bash
set -Eeuo pipefail

# MongoDB configuration
MONGO_URI="${MONGO_URI:-mongodb://localhost:27017}"
DB_NAME="${MONGODB_DATABASE:-cms}"

# Project directories
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../../.." && pwd)"
DATA_DIR="$PROJECT_ROOT/database/mongodb/data"

# Find JSON files
shopt -s nullglob
JSON_FILES=("$DATA_DIR"/*.json)

if [[ ${#JSON_FILES[@]} -eq 0 ]]; then
    echo "Error: No JSON files found in $DATA_DIR"
    exit 1
fi

echo "Database: $DB_NAME"
echo "WARNING: Existing collections with matching names will be replaced."

read -r -p "Continue? Type YES to proceed: " CONFIRM

if [[ "$CONFIRM" != "YES" ]]; then
    echo "Import cancelled."
    exit 0
fi

# Import each JSON file as a collection
for FILE in "${JSON_FILES[@]}"; do
    COLLECTION=$(basename "$FILE" .json)

    echo "Importing collection: $COLLECTION"

    mongoimport \
        --uri="$MONGO_URI" \
        --db="$DB_NAME" \
        --collection="$COLLECTION" \
        --file="$FILE" \
        --jsonArray \
        --drop
done

echo "MongoDB import completed successfully!"
