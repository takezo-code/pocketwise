@echo off
cd /d "%~dp0.."
docker compose down -v
docker compose up --build -d
echo Data reset. The demo data was created again for the last six months.
