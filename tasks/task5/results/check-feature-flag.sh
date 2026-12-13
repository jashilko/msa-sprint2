#!/bin/bash
set -euo pipefail

echo "▶️ Проверка Feature Flag (X-Feature-Enabled: true)..."

kubectl exec traffic-generator -- \
  curl -fsS -H "X-Feature-Enabled: true" http://booking-service/ping

echo
