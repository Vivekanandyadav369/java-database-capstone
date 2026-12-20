
#!/usr/bin/env bash
set -euo pipefail

TIMESTAMP=$(date +"%Y-%m-%d_%H-%M-%S")
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
BACKUP_DIR="$SCRIPT_DIR/backups/cms_${TIMESTAMP}"

mkdir -p "$BACKUP_DIR"

echo "Starting MongoDB backup..."

mongodump \
    --uri="mongodb://localhost:27017" \
    --db=cms \
    --out="$BACKUP_DIR"

echo "MongoDB backup successful!"
echo "Saved at: $BACKUP_DIR"
