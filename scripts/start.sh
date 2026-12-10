#!/usr/bin/env sh
set -e
cd "$(dirname "$0")/.."
docker compose up --build -d
echo "Pocketwise is starting at http://localhost:8080"
echo "API docs: http://localhost:8080/swagger-ui.html"
