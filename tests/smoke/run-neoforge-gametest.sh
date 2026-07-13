#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SANDBOX_DIR="${SANDBOX_DIR:-$HOME/code/sandbox/Joban-Client-Mod}"
TIMEOUT_SECONDS="${TIMEOUT_SECONDS:-180}"
LOG_FILE="${LOG_FILE:-$SANDBOX_DIR/neoforge/build/gameTest/runGameTestServer/output.log}"

cd "$ROOT_DIR"

bash ./tests/smoke/sync-sandbox.sh

cd "$SANDBOX_DIR"
mkdir -p "$(dirname "$LOG_FILE")"
rm -f "$LOG_FILE"

set +e
timeout --signal=TERM --kill-after=20s "${TIMEOUT_SECONDS}s" \
  bash ./gradlew neoforge:runGameTestServer -Pminecraft_version=1.21.1 --no-daemon \
  >"$LOG_FILE" 2>&1 < /dev/null
TIMEOUT_STATUS=$?
set -e

if rg -q "required tests failed|BUILD FAILED|\\bfailed at\\b|\\bfailed$" "$LOG_FILE"; then
  echo "NeoForge GameTest smoke reported failures." >&2
  tail -n 120 "$LOG_FILE" >&2 || true
  exit 1
fi

if rg -q "All [0-9]+ required tests passed|BUILD SUCCESSFUL" "$LOG_FILE"; then
  echo "NeoForge GameTest smoke passed. Log: $LOG_FILE"
  exit 0
fi

if [[ "$TIMEOUT_STATUS" -ne 0 ]]; then
  echo "NeoForge GameTest smoke exited with status=$TIMEOUT_STATUS" >&2
fi

tail -n 120 "$LOG_FILE" >&2 || true
echo "NeoForge GameTest smoke did not produce the expected success markers." >&2
exit 1
