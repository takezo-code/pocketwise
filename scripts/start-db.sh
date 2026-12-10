#!/usr/bin/env sh
set -e
cd "$(dirname "$0")/.."
docker compose up -d postgres
echo "PostgreSQL is running on localhost:5434 (database, user and password: pocketwise)"
echo "Run the app from your IDE or with: mvn spring-boot:run"
