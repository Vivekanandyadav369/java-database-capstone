
#!/usr/bin/env bash
set -Eeuo pipefail

# MongoDB configuration
MONGO_URI="${MONGO_URI:-mongodb://localhost:27017}"
DB_NAME="${MONGODB_DATABASE:-cms}"

# Project directories
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(cd "$SCRIPT_DIR/../../.." && pwd)"
DATA_DIR="$PROJECT_ROOT/database/mongodb/data"

mkdir -p "$DATA_DIR"

echo "Exporting MongoDB database: $DB_NAME"

# Get all collection names
COLLECTIONS=$(mongosh "$MONGO_URI" --quiet \
    --eval "db.getSiblingDB('$DB_NAME').getCollectionNames().forEach(name => print(name))")

if [[ -z "${COLLECTIONS//[[:space:]]/}" ]]; then
    echo "No collections found in database: $DB_NAME"
    exit 0
fi

# Export each collection as a JSON array
while IFS= read -r COLLECTION; do
    [[ -z "$COLLECTION" ]] && continue

    echo "Exporting collection: $COLLECTION"

    mongoexport \
        --uri="$MONGO_URI" \
        --db="$DB_NAME" \
        --collection="$COLLECTION" \
        --jsonArray \
        --out="$DATA_DIR/${COLLECTION}.json"

done <<< "$COLLECTIONS"

echo "MongoDB export completed successfully!"
echo "Export directory: $DATA_DIR"
