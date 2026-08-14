#!/bin/bash
set -e

echo "=========================================="
echo " Running Frontend Tests                   "
echo "=========================================="

CI=true npm test -- --watchAll=false