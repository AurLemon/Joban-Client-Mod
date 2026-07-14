#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SANDBOX_DIR="${SANDBOX_DIR:-$HOME/code/sandbox/Joban-Client-Mod}"
VISUAL_WORLD="${VISUAL_WORLD:-Visual Smoke World}"
TIMEOUT_SECONDS="${TIMEOUT_SECONDS:-360}"
READY_SECONDS="${READY_SECONDS:-240}"
WORLD_DIR="$SANDBOX_DIR/neoforge/run/saves/$VISUAL_WORLD"
SCREENSHOT_DIR="$SANDBOX_DIR/neoforge/run/screenshots"

if [[ "$VISUAL_WORLD" == "Visual Smoke World" ]]; then
  SOURCE_WORLD="$SANDBOX_DIR/neoforge/run/saves/New World"
  if [[ ! -d "$SOURCE_WORLD" ]]; then
    echo "Missing base visual world: $SOURCE_WORLD" >&2
    exit 1
  fi
  rm -rf "$WORLD_DIR"
  cp -a "$SOURCE_WORLD" "$WORLD_DIR"
  rm -rf "$WORLD_DIR/region" "$WORLD_DIR/entities" "$WORLD_DIR/poi" "$WORLD_DIR/playerdata" \
    "$WORLD_DIR/mtr" "$WORLD_DIR/DIM-1" "$WORLD_DIR/DIM1" "$WORLD_DIR/datapacks"
elif [[ ! -d "$WORLD_DIR" ]]; then
  echo "Missing isolated visual world: $WORLD_DIR" >&2
  exit 1
fi

bash "$ROOT_DIR/tests/smoke/sync-sandbox.sh"
rm -rf "$WORLD_DIR/datapacks/jsblock_visual_smoke"
mkdir -p "$WORLD_DIR/datapacks"
cp -R "$ROOT_DIR/tests/visual/datapack" "$WORLD_DIR/datapacks/jsblock_visual_smoke"

mkdir -p "$SCREENSHOT_DIR"
rm -f "$SCREENSHOT_DIR/visual-smoke.png"
before_count="$(find "$SCREENSHOT_DIR" -maxdepth 1 -type f -name '*.png' | wc -l)"

cd "$SANDBOX_DIR"
setsid xvfb-run -a timeout --signal=TERM --kill-after=20s "${TIMEOUT_SECONDS}s" \
  bash -c '
    bash ./gradlew :neoforge:runClient -Pminecraft_version=1.21.1 \
      "-Pjcm_visual_world=$1" --no-daemon >/tmp/jcm-visual-smoke.log 2>&1 &
    client_pid=$!
    deadline=$((SECONDS + $2))
    while (( SECONDS < deadline )); do
      if [[ -f neoforge/run/logs/latest.log ]] && rg -q "Dev joined the game" neoforge/run/logs/latest.log; then
        break
      fi
      if ! kill -0 "$client_pid" >/dev/null 2>&1; then
        tail -n 120 /tmp/jcm-visual-smoke.log >&2 || true
        exit 1
      fi
      sleep 1
    done
    if ! [[ -f neoforge/run/logs/latest.log ]] || ! rg -q "Dev joined the game" neoforge/run/logs/latest.log; then
      echo "Visual client did not finish joining the test world." >&2
      tail -n 160 neoforge/run/logs/latest.log >&2 || true
      exit 1
    fi
    javac -d /tmp/jcm-visual-smoke "$3/tests/visual/CaptureScreenshot.java"
    deadline=$((SECONDS + $2))
    while (( SECONDS < deadline )); do
      if rg -q "VISUAL_SMOKE_BLOCKS_READY" neoforge/run/logs/latest.log; then
        break
      fi
      sleep 1
    done
    if ! rg -q "VISUAL_SMOKE_BLOCKS_READY" neoforge/run/logs/latest.log; then
      echo "Visual datapack did not finish placing the PIDS test block after reload." >&2
      tail -n 160 neoforge/run/logs/latest.log >&2 || true
      exit 1
    fi
    java -cp /tmp/jcm-visual-smoke CaptureScreenshot 5000 neoforge/run/screenshots/visual-smoke.png
    kill "$client_pid" >/dev/null 2>&1 || true
    wait "$client_pid" || true
  ' bash "$VISUAL_WORLD" "$READY_SECONDS" "$ROOT_DIR"
after_count="$(find "$SCREENSHOT_DIR" -maxdepth 1 -type f -name '*.png' | wc -l)"
if (( after_count <= before_count )); then
  echo "Visual smoke finished without a new screenshot." >&2
  exit 1
fi
echo "NeoForge visual smoke passed. Screenshots: $SCREENSHOT_DIR"
