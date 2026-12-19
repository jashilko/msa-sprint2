#!/bin/bash
set -euo pipefail

echo "▶️ Checking canary release (90% v1, 10% v2)..."

kubectl exec traffic-generator -- sh -c '
i=1
while [ "$i" -le 100 ]; do
  curl -fsS http://booking-service/ping
  printf "\n"
  i=$((i+1))
done
' | sort | uniq -c
