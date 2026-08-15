#!/bin/bash
set -e

echo "=========================================="
echo " Running Book Illustrator Tests           "
echo "=========================================="

echo ""
echo "[1/2] Running backend tests..."
cd backend
./mvnw test

echo ""
echo "[2/2] Running frontend tests..."
cd ../frontend
CI=true npm test -- --watchAll=false

echo ""
echo "All tests passed."