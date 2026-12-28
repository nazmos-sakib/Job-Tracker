#!/usr/bin/env bash

set -euo pipefail

DEPLOY_DIR="/srv/dev-disk-by-uuid-12345678-abcd-1234/appdata/job-tracker"

cd "$DEPLOY_DIR"

echo "[$(date -Is)] Checking Job Tracker image"

docker compose pull

echo "[$(date -Is)] Applying container updates"

docker compose up -d --remove-orphans

echo "[$(date -Is)] Current container status"

docker compose ps

echo "[$(date -Is)] Update check completed"