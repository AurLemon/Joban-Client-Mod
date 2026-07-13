#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SANDBOX_DIR="${SANDBOX_DIR:-$HOME/code/sandbox/Joban-Client-Mod}"
TIMEOUT_SECONDS="${TIMEOUT_SECONDS:-180}"
READY_TIMEOUT_SECONDS="${READY_TIMEOUT_SECONDS:-90}"
READY_GRACE_SECONDS="${READY_GRACE_SECONDS:-8}"
LOG_FILE="${LOG_FILE:-$ROOT_DIR/neoforge/run/logs/latest.log}"
GRADLE_ARGS=("$@")
XVFB_TMP_BEFORE="${XVFB_TMP_BEFORE:-}"

if [[ "${SANDBOX_SYNCED:-0}" != "1" && "$ROOT_DIR" != "$SANDBOX_DIR" ]]; then
  cd "$ROOT_DIR"
  bash ./tests/smoke/sync-sandbox.sh
  exec env SANDBOX_SYNCED=1 SANDBOX_DIR="$SANDBOX_DIR" \
    bash "$SANDBOX_DIR/tests/smoke/run-neoforge-client-headless.sh" "${GRADLE_ARGS[@]}"
fi

cleanup_stale_xvfb() {
  mapfile -t xvfb_pids < <(pgrep -f '^Xvfb :[0-9]+' || true)
  if (( ${#xvfb_pids[@]} == 0 )); then
    return 0
  fi

  for pid in "${xvfb_pids[@]}"; do
    local cmdline
    local auth_dir
    cmdline="$(ps -p "$pid" -o args= 2>/dev/null || true)"
    if [[ "$cmdline" == *"/tmp/xvfb-run."* ]]; then
      auth_dir="$(sed -n 's/.*-auth \([^ ]*\/tmp\/xvfb-run\.[^/]*\)\/Xauthority.*/\1/p' <<<"$cmdline")"
      kill "$pid" >/dev/null 2>&1 || true
      for _ in 1 2 3 4 5; do
        if ! kill -0 "$pid" >/dev/null 2>&1; then
          break
        fi
        sleep 1
      done
      if kill -0 "$pid" >/dev/null 2>&1; then
        kill -9 "$pid" >/dev/null 2>&1 || true
      fi
      if [[ -n "$auth_dir" && -d "$auth_dir" ]]; then
        rm -rf "$auth_dir" || true
      fi
    fi
  done
}

snapshot_xvfb_tmp_dirs() {
  find /tmp -maxdepth 1 -type d -name 'xvfb-run.*' -printf '%f\n' 2>/dev/null | sort
}

cleanup_new_xvfb_tmp_dirs() {
  local before_file
  before_file="$(mktemp)"
  printf '%s\n' "$XVFB_TMP_BEFORE" | sed '/^$/d' | sort >"$before_file"

  while IFS= read -r dir_name; do
    [[ -z "$dir_name" ]] && continue
    if ! rg -qx "$dir_name" "$before_file"; then
      rm -rf "/tmp/$dir_name" || true
    fi
  done < <(snapshot_xvfb_tmp_dirs)

  rm -f "$before_file"
}

cleanup() {
  if [[ -n "${CLIENT_WRAPPER_PID:-}" ]]; then
    kill -- "-${CLIENT_WRAPPER_PID}" >/dev/null 2>&1 || true
  fi
  pkill -f 'java .*forgeclientdev' >/dev/null 2>&1 || true
  pkill -f 'gradlew .*runClient' >/dev/null 2>&1 || true
  cleanup_stale_xvfb
  cleanup_new_xvfb_tmp_dirs
}

trap cleanup EXIT INT TERM

require_client_alive() {
  if [[ -z "${CLIENT_WRAPPER_PID:-}" ]] || ! kill -0 "$CLIENT_WRAPPER_PID" >/dev/null 2>&1; then
    echo "Headless client exited before smoke verification completed." >&2
    return 1
  fi
}

wait_for_ready_stability() {
  local deadline=$((SECONDS + READY_GRACE_SECONDS))
  while (( SECONDS < deadline )); do
    if [[ -n "${CLIENT_WRAPPER_PID:-}" ]] && ! kill -0 "$CLIENT_WRAPPER_PID" >/dev/null 2>&1; then
      return 0
    fi
    sleep 1
  done
  return 0
}

wait_for_log() {
  local pattern="$1"
  local deadline=$((SECONDS + READY_TIMEOUT_SECONDS))
  while (( SECONDS < deadline )); do
    if [[ -f "$LOG_FILE" ]] && rg -q "$pattern" "$LOG_FILE"; then
      return 0
    fi
    if [[ -n "${CLIENT_WRAPPER_PID:-}" ]] && ! kill -0 "$CLIENT_WRAPPER_PID" >/dev/null 2>&1; then
      echo "Headless client exited before log pattern was observed: $pattern" >&2
      if [[ -f "$LOG_FILE" ]]; then
        tail -n 80 "$LOG_FILE" >&2 || true
      fi
      return 1
    fi
    sleep 1
  done
  echo "Timed out waiting for client log pattern: $pattern" >&2
  if [[ -f "$LOG_FILE" ]]; then
    tail -n 80 "$LOG_FILE" >&2 || true
  fi
  return 1
}

cd "$ROOT_DIR"
XVFB_TMP_BEFORE="$(snapshot_xvfb_tmp_dirs || true)"
cleanup
rm -f "$LOG_FILE"
if [[ -d "$ROOT_DIR/neoforge/build" ]]; then
  chmod -R u+w "$ROOT_DIR/neoforge/build" 2>/dev/null || true
  find "$ROOT_DIR/neoforge/build" -exec chmod u+w {} + 2>/dev/null || true
fi

export SDL_AUDIODRIVER="${SDL_AUDIODRIVER:-dummy}"
export ALSOFT_DRIVERS="${ALSOFT_DRIVERS:-null}"
export JCM_CLIENT_SMOKE_EXPECT_VEHICLE_SCRIPT_ID="${JCM_CLIENT_SMOKE_EXPECT_VEHICLE_SCRIPT_ID:-jcm_runtime_smoke_vehicle_script}"
export JCM_CLIENT_SMOKE_EXPECT_VEHICLE_ID="${JCM_CLIENT_SMOKE_EXPECT_VEHICLE_ID:-sp1900_cab_1}"
export JCM_CLIENT_SMOKE_EXPECT_PIDS_RUNTIME_TEXT="${JCM_CLIENT_SMOKE_EXPECT_PIDS_RUNTIME_TEXT:-Central|12|Express}"
export JAVA_TOOL_OPTIONS="${JAVA_TOOL_OPTIONS:-} -DJCM_CLIENT_SMOKE_EXPECT_VEHICLE_SCRIPT_ID=${JCM_CLIENT_SMOKE_EXPECT_VEHICLE_SCRIPT_ID} -DJCM_CLIENT_SMOKE_EXPECT_VEHICLE_ID=${JCM_CLIENT_SMOKE_EXPECT_VEHICLE_ID} -DJCM_CLIENT_SMOKE_EXPECT_PIDS_RUNTIME_TEXT=${JCM_CLIENT_SMOKE_EXPECT_PIDS_RUNTIME_TEXT}"

setsid xvfb-run -a timeout --signal=TERM --kill-after=20s "${TIMEOUT_SECONDS}s" \
  bash ./gradlew :neoforge:runClient -Pminecraft_version=1.21.1 --no-daemon "${GRADLE_ARGS[@]}" &
CLIENT_WRAPPER_PID=$!

require_client_alive
wait_for_log 'Joban Client Mod NeoForge client initialized'
require_client_alive
wait_for_log 'Reloading ResourceManager: vanilla, mod_resources, mod/mtr, mod/jsblock, mod/neoforge'
require_client_alive
wait_for_log 'JCM client scripting reload summary: vehicleScripts=[1-9][0-9]*'
require_client_alive
wait_for_log "JCM client smoke vehicle script check: id=${JCM_CLIENT_SMOKE_EXPECT_VEHICLE_SCRIPT_ID}, loaded=true"
require_client_alive
wait_for_log "JCM client smoke vehicle mapping check: vehicleId=${JCM_CLIENT_SMOKE_EXPECT_VEHICLE_ID}, scriptId=${JCM_CLIENT_SMOKE_EXPECT_VEHICLE_SCRIPT_ID}, scriptLoaded=true"
require_client_alive
wait_for_log "JCM client smoke pids runtime check: resolved=${JCM_CLIENT_SMOKE_EXPECT_PIDS_RUNTIME_TEXT}"
wait_for_ready_stability

cleanup
wait "$CLIENT_WRAPPER_PID" || true
echo "NeoForge headless client smoke passed. Log: $LOG_FILE"
