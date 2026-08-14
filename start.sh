#!/bin/bash
set -e

echo "=========================================="
echo " Starting Book Illustrator Web (Frontend) "
echo "=========================================="

# create .env
if [ ! -f .env ]; then
  echo "[1/3] .env not found, copying from .env.example..."
  cp .env.example .env
else
  echo "[1/3] Found existing .env file."
fi

# check and install dependencies
if [ ! -d "node_modules" ]; then
  echo "[2/3] Installing dependencies..."
  npm install
else
  echo "[2/3] Dependencies already installed."
fi

# run React Web
echo "[3/3] Starting React Web App..."
npm start