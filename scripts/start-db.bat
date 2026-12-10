@echo off
cd /d "%~dp0.."
docker compose up -d postgres
echo PostgreSQL is running on localhost:5434 (database, user and password: pocketwise)
echo Run the app from your IDE.
