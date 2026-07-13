#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$ROOT_DIR"

echo "[1/9] Auditing Youer structure smoke coverage"
bash ./tests/smoke/check-youer-structure-smoke-coverage.sh

echo "[2/9] Auditing NeoForge resource coverage"
bash ./tests/smoke/check-neoforge-resource-coverage.sh

echo "[3/9] Syncing sandbox"
bash ./tests/smoke/sync-sandbox.sh

echo "[4/9] Running server block smoke"
bash ./tests/smoke/run-youer-server-smoke.sh

echo "[5/9] Running server structure smoke"
bash ./tests/smoke/run-youer-server-structure-smoke.sh

echo "[6/9] Running server runtime smoke"
bash ./tests/smoke/run-youer-server-runtime-smoke.sh

echo "[7/9] Running headless client smoke"
bash ./tests/smoke/run-neoforge-client-headless.sh

echo "[8/9] Running NeoForge tests"
bash ./tests/smoke/run-neoforge-tests.sh

echo "[9/9] Running NeoForge GameTest smoke"
bash ./tests/smoke/run-neoforge-gametest.sh

echo "All smoke checks passed."
