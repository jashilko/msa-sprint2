#!/bin/bash

set -euo pipefail

echo "▶️ Testing fallback from v1 to v2..."

for i in $(seq 1 10); do
    RESPONSE=$(kubectl exec traffic-generator -- \
        curl -fsS http://booking-service/ping)

    if [ "$RESPONSE" != "pong-v2" ]; then
        echo "❌ Request $i failed: $RESPONSE"
        exit 1
    fi
done

echo "✅ Fallback from v1 to v2 succeeded!"