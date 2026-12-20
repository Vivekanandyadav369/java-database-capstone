
#!/usr/bin/env bash
set -euo pipefail

TIMESTAMP=$(date +"%Y-%m-%d_%H-%M-%S")
BACKUP_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)/backups"

mkdir -p "$BACKUP_DIR"

BACKUP_FILE="$BACKUP_DIR/cms_${TIMESTAMP}.sql"

echo "Starting MySQL backup..."

mysqldump \
    -h 127.0.0.1 \
    -P 3307 \
    -u root \
    -p \
    --databases cms \
    --routines \
    --triggers \
    --events \
    --single-transaction \
    --result-file="$BACKUP_FILE"

echo "MySQL backup successful!"
echo "Saved at: $BACKUP_FILE"
