#!/bin/bash
set -e

echo "=========================================="
echo " Starting Book Illustrator (Backend)      "
echo "=========================================="

# find java home
if [ -n "$JAVA_HOME" ]; then
  if [[ "$JAVA_HOME" =~ ^[a-zA-Z]:\\ ]]; then
    DRIVE_LETTER=$(echo "${JAVA_HOME:0:1}" | tr '[:upper:]' '[:lower:]')
    REST_PATH=$(echo "${JAVA_HOME:2}" | tr '\\' '/')
    export JAVA_HOME="/${DRIVE_LETTER}${REST_PATH}"
  fi
elif command -v java &> /dev/null; then
  JAVA_PATH=$(dirname "$(dirname "$(command -v java)")")
  export JAVA_HOME="$JAVA_PATH"
fi

# check .env
if [ ! -f .env ]; then
  echo "[1/3] .env not found, copying from .env.example..."
  cp .env.example .env
  echo "Please ensure GEMINI_API_KEY is configured in .env"
else
  echo "[1/3] Found existing .env file."
fi

# start PostgreSQL
echo "[2/3] Starting database container..."
docker compose up -d

# run Spring Boot
echo "[3/3] Starting Spring Boot application..."
./mvnw spring-boot:run