#!/bin/bash
set -e

echo "=========================================="
echo " Starting Book Illustrator (Linux/macOS) "
echo "=========================================="

if [ ! -f .env ]; then
  echo "[1/3] .env not found, copying from .env.example..."
  cp .env.example .env
  echo "[!] Please configure GEMINI_API_KEY in .env"
  exit 1
else
  echo "[1/3] Found existing .env file."
fi

echo "[2/3] Starting database container..."
docker compose up -d --remove-orphans

echo "Waiting for database to be fully ready..."
sleep 5

echo "[3/3] Starting backend and frontend..."

(
  cd backend
  chmod +x mvnw start.sh 2>/dev/null || true
  ./start.sh
) &
BACKEND_PID=$!

(
  cd frontend
  chmod +x start.sh 2>/dev/null || true
  ./start.sh
) &
FRONTEND_PID=$!

trap 'kill $BACKEND_PID $FRONTEND_PID 2>/dev/null || true' EXIT

wait