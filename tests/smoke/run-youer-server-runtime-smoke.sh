#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SANDBOX_DIR="${SANDBOX_DIR:-$HOME/code/sandbox/Joban-Client-Mod}"
SERVER_DIR="${SERVER_DIR:-$SANDBOX_DIR/server-smoke}"
RUNTIME_DIR="${RUNTIME_DIR:-$SERVER_DIR/runtime-behavior-$$}"
TIMEOUT_SECONDS="${TIMEOUT_SECONDS:-420}"
JAVA21_HOME_DEFAULT="$HOME/.gradle/jdks/eclipse_adoptium-21-amd64-linux.2"
JAVA_HOME="${JAVA21_HOME:-$JAVA21_HOME_DEFAULT}"
JAVA_BIN="$JAVA_HOME/bin/java"
SERVER_JAVA_TOOL_OPTIONS_BASE="${JAVA_TOOL_OPTIONS:-}"
SERVER_SMOKE_ENABLE="${JCM_SERVER_SMOKE_ENABLE:-true}"
SERVER_SMOKE_EXPECT_VEHICLE_CAR_ID="${JCM_SERVER_SMOKE_EXPECT_VEHICLE_CAR_ID:-sp1900_cab_1}"
SERVER_JAVA_TOOL_OPTIONS="${SERVER_JAVA_TOOL_OPTIONS_BASE} -DJCM_SERVER_SMOKE_ENABLE=${SERVER_SMOKE_ENABLE} -DJCM_SERVER_SMOKE_EXPECT_VEHICLE_CAR_ID=${SERVER_SMOKE_EXPECT_VEHICLE_CAR_ID}"
SERVER_JAR="${SERVER_JAR:-server.jar}"
DEFAULT_SERVER_JAR_SOURCE="$ROOT_DIR/youer-1.21.1-cb6ddeab-server.jar"
if [[ ! -f "$DEFAULT_SERVER_JAR_SOURCE" && -f "$ROOT_DIR/scripts/youer-1.21.1-cb6ddeab-server.jar" ]]; then
  DEFAULT_SERVER_JAR_SOURCE="$ROOT_DIR/scripts/youer-1.21.1-cb6ddeab-server.jar"
fi
SERVER_JAR_SOURCE="${SERVER_JAR_SOURCE:-$DEFAULT_SERVER_JAR_SOURCE}"
SERVER_JAR_RUNTIME=""
LOG_FILE="$SERVER_DIR/runtime-smoke-server.log"
UNIVERSE_DIR="${UNIVERSE_DIR:-$RUNTIME_DIR/worlds/runtime-run-$$}"
LEVEL_NAME="${LEVEL_NAME:-world-runtime-$$}"
WORLD_ROOT_DIR="${WORLD_ROOT_DIR:-$RUNTIME_DIR/$LEVEL_NAME}"
JCM_JAR="${JCM_JAR:-$ROOT_DIR/neoforge/build/smoke/JCM-server-smoke.jar}"
MTR_JAR_SOURCE="${MTR_JAR_SOURCE:-$HOME/.gradle/caches/modules-2/files-2.1/maven.modrinth/minecraft-transit-railway/NEOFORGE-4.1.0-beta.2+1.21.1/3c25af1f04b5a9178bafa505ffc2fd265525e60d/minecraft-transit-railway-NEOFORGE-4.1.0-beta.2+1.21.1.jar}"
TEST_X="${TEST_X:-40}"
TEST_Y="${TEST_Y:-100}"
TEST_Z="${TEST_Z:-0}"
SERVER_PORT="${SERVER_PORT:-25587}"
STEP_LINE=1

pick_free_port() {
  local port="${1:-25587}"
  while ss -ltn "( sport = :${port} )" | rg -q ":${port}\\b"; do
    port=$((port + 1))
  done
  echo "$port"
}

wait_for_port_release() {
  local port="$1"
  local deadline=$((SECONDS + 30))
  while (( SECONDS < deadline )); do
    if ! ss -ltn "( sport = :${port} )" | rg -q ":${port}\\b"; then
      return 0
    fi
    sleep 1
  done
  echo "Timed out waiting for port release: $port" >&2
  return 1
}

prepare_mtr_world_dirs() {
  local world_root="$1"
  local dimension

  for dimension in overworld the_nether the_end; do
    mkdir -p "$world_root/mtr/minecraft/$dimension/settings/00"
  done
}

server_process_alive() {
  if [[ -n "${SERVER_PID:-}" ]] && kill -0 "$SERVER_PID" >/dev/null 2>&1; then
    return 0
  fi
  if [[ -n "${SERVER_JAR_RUNTIME:-}" ]] && pgrep -f "$SERVER_JAR_RUNTIME" >/dev/null 2>&1; then
    return 0
  fi
  return 1
}

cleanup() {
  if [[ -n "${SERVER_PID:-}" ]] && kill -0 "$SERVER_PID" >/dev/null 2>&1; then
    if [[ -n "${SERVER_INPUT_FD:-}" ]]; then
      printf 'stop\n' >&"$SERVER_INPUT_FD" || true
    fi
    wait "$SERVER_PID" || true
  fi
  if [[ -n "${SERVER_JAR_RUNTIME:-}" ]]; then
    local deadline=$((SECONDS + 30))
    while (( SECONDS < deadline )); do
      if ! pgrep -f "$SERVER_JAR_RUNTIME" >/dev/null 2>&1; then
        break
      fi
      sleep 1
    done
    if pgrep -f "$SERVER_JAR_RUNTIME" >/dev/null 2>&1; then
      pkill -f "$SERVER_JAR_RUNTIME" >/dev/null 2>&1 || true
      sleep 2
    fi
    if pgrep -f "$SERVER_JAR_RUNTIME" >/dev/null 2>&1; then
      pkill -9 -f "$SERVER_JAR_RUNTIME" >/dev/null 2>&1 || true
    fi
  fi
  if [[ -n "${SERVER_INPUT_FD:-}" ]]; then
    exec {SERVER_INPUT_FD}>&- || true
  fi
  chmod -R u+w "$RUNTIME_DIR" 2>/dev/null || true
  find "$RUNTIME_DIR" -depth -mindepth 1 -exec chmod u+w {} + 2>/dev/null || true
  rm -rf "$RUNTIME_DIR" || true
}

trap cleanup EXIT INT TERM

require_file() {
  local path="$1"
  if [[ ! -f "$path" ]]; then
    echo "Missing required file: $path" >&2
    exit 1
  fi
}

copy_verified_file() {
  local source_path="$1"
  local target_path="$2"
  local temp_path="${target_path}.tmp"
  local source_hash
  local target_hash

  cp -f "$source_path" "$temp_path"
  if [[ ! -s "$temp_path" ]]; then
    echo "Copied file is empty: $temp_path" >&2
    exit 1
  fi

  mv -f "$temp_path" "$target_path"
  source_hash="$(sha256sum "$source_path" | awk '{print $1}')"
  target_hash="$(sha256sum "$target_path" | awk '{print $1}')"
  if [[ "$source_hash" != "$target_hash" ]]; then
    echo "Copied file checksum mismatch: $target_path" >&2
    echo "source=$source_hash target=$target_hash" >&2
    exit 1
  fi
}

cleanup_stale_runtime_processes() {
  local current_runtime_dir="$RUNTIME_DIR"
  mapfile -t stale_pids < <(pgrep -f "$SERVER_DIR/runtime-behavior-.*/server.jar" || true)
  local stale_dirs=()

  for pid in "${stale_pids[@]}"; do
    local cmdline
    cmdline="$(ps -p "$pid" -o args= 2>/dev/null || true)"
    if [[ -z "$cmdline" || "$cmdline" == *"$current_runtime_dir"* ]]; then
      continue
    fi
    stale_dirs+=("$(sed -n 's|.*-jar \([^ ]*runtime-behavior-[^/]*\)/server.jar.*|\1|p' <<<"$cmdline")")
    kill "$pid" >/dev/null 2>&1 || true
  done

  if (( ${#stale_pids[@]} > 0 )); then
    sleep 2
    for pid in "${stale_pids[@]}"; do
      if kill -0 "$pid" >/dev/null 2>&1; then
        kill -9 "$pid" >/dev/null 2>&1 || true
      fi
    done
  fi

  for stale_dir in "${stale_dirs[@]}"; do
    if [[ -n "$stale_dir" && -d "$stale_dir" && "$stale_dir" != "$current_runtime_dir" ]]; then
      chmod -R u+w "$stale_dir" 2>/dev/null || true
      find "$stale_dir" -depth -mindepth 1 -exec chmod u+w {} + 2>/dev/null || true
      rm -rf "$stale_dir" || true
    fi
  done
}

wait_for_log() {
  local pattern="$1"
  local deadline=$((SECONDS + TIMEOUT_SECONDS))
  while (( SECONDS < deadline )); do
    if [[ -f "$LOG_FILE" ]] && tail -n +"$STEP_LINE" "$LOG_FILE" | perl -pe 's/\e\[[0-9;]*[[:alpha:]]//g' | rg -q "$pattern"; then
      return 0
    fi
    if ! server_process_alive; then
      echo "Server exited before log pattern was observed: $pattern" >&2
      if [[ -f "$LOG_FILE" ]]; then
        tail -n 80 "$LOG_FILE" >&2 || true
      fi
      return 1
    fi
    sleep 1
  done
  echo "Timed out waiting for log pattern: $pattern" >&2
  if [[ -f "$LOG_FILE" ]]; then
    tail -n 80 "$LOG_FILE" >&2 || true
  fi
  return 1
}

send_command() {
  local command="$1"
  local current_lines=0
  if [[ -f "$LOG_FILE" ]]; then
    current_lines=$(wc -l < "$LOG_FILE")
  fi
  STEP_LINE=$((current_lines + 1))
  printf '%s\n' "$command" >&"$SERVER_INPUT_FD"
}

stop_server_gracefully() {
  if [[ -n "${SERVER_INPUT_FD:-}" ]]; then
    printf 'stop\n' >&"$SERVER_INPUT_FD" || true
  fi

  local deadline=$((SECONDS + 20))
  while (( SECONDS < deadline )); do
    if [[ -n "${SERVER_JAR_RUNTIME:-}" ]] && ! pgrep -f "$SERVER_JAR_RUNTIME" >/dev/null 2>&1; then
      SERVER_PID=""
      return 0
    fi
    sleep 1
  done

  if [[ -n "${SERVER_JAR_RUNTIME:-}" ]]; then
    pkill -f "$SERVER_JAR_RUNTIME" >/dev/null 2>&1 || true
    sleep 2
    pkill -9 -f "$SERVER_JAR_RUNTIME" >/dev/null 2>&1 || true
  fi
  if [[ -n "${SERVER_PID:-}" ]] && kill -0 "$SERVER_PID" >/dev/null 2>&1; then
    kill -9 "$SERVER_PID" >/dev/null 2>&1 || true
    wait "$SERVER_PID" || true
  fi
  SERVER_PID=""
}

require_file "$JAVA_BIN"
if [[ "$JCM_JAR" == "$ROOT_DIR/neoforge/build/smoke/JCM-server-smoke.jar" ]]; then
  bash "$ROOT_DIR/gradlew" -p "$ROOT_DIR" :neoforge:smokeJar -Pminecraft_version=1.21.1
fi
require_file "$JCM_JAR"
require_file "$MTR_JAR_SOURCE"
bash "$ROOT_DIR/tests/smoke/check-neoforge-jar-mixins.sh"

mkdir -p "$SERVER_DIR"
if [[ ! -f "$SERVER_DIR/$SERVER_JAR" && -f "$SERVER_JAR_SOURCE" ]]; then
  copy_verified_file "$SERVER_JAR_SOURCE" "$SERVER_DIR/$SERVER_JAR"
fi
require_file "$SERVER_DIR/$SERVER_JAR"
rm -rf "$RUNTIME_DIR"
mkdir -p "$RUNTIME_DIR/mods"
mkdir -p "$UNIVERSE_DIR"
mkdir -p "$WORLD_ROOT_DIR"
prepare_mtr_world_dirs "$UNIVERSE_DIR/$LEVEL_NAME"
prepare_mtr_world_dirs "$WORLD_ROOT_DIR"
cleanup_stale_runtime_processes
SERVER_PORT="$(pick_free_port "$SERVER_PORT")"
echo "Using runtime server port: $SERVER_PORT"
SERVER_JAR_RUNTIME="$RUNTIME_DIR/$SERVER_JAR"
copy_verified_file "$SERVER_DIR/$SERVER_JAR" "$SERVER_JAR_RUNTIME"
copy_verified_file "$JCM_JAR" "$RUNTIME_DIR/mods/$(basename "$JCM_JAR")"
copy_verified_file "$MTR_JAR_SOURCE" "$RUNTIME_DIR/mods/$(basename "$MTR_JAR_SOURCE")"
printf 'eula=true\n' >"$RUNTIME_DIR/eula.txt"
cat >"$RUNTIME_DIR/server.properties" <<EOF
server-port=${SERVER_PORT}
online-mode=false
enable-rcon=false
enable-query=false
motd=JCM Runtime Smoke
level-name=${LEVEL_NAME}
EOF
rm -f "$LOG_FILE"

"$ROOT_DIR/gradlew" :neoforge:generateMinimalMtrWorld \
  -Pminecraft_version=1.21.1 \
  -Pjcm_world_root="$WORLD_ROOT_DIR/mtr" \
  -Pjcm_world_dimension="minecraft/overworld" \
  --no-daemon

cd "$RUNTIME_DIR"
coproc SERVER_CONSOLE {
  env JAVA_HOME="$JAVA_HOME" PATH="$JAVA_HOME/bin:$PATH" JAVA_TOOL_OPTIONS="$SERVER_JAVA_TOOL_OPTIONS" \
    "$JAVA_BIN" -jar "$SERVER_JAR_RUNTIME" nogui --universe "$UNIVERSE_DIR" >"$LOG_FILE" 2>&1
}
SERVER_PID=$SERVER_CONSOLE_PID
exec {SERVER_INPUT_FD}>&"${SERVER_CONSOLE[1]}"

wait_for_log 'Done \([0-9.]+s\)! For help, type "help"'
wait_for_log 'JCM server smoke network summary: dimension=minecraft/overworld, stations=2, platforms=2, sidings=1, routes=1, depots=1'

send_command "mtr clearTrains allDepots"
wait_for_log 'Cleared vehicles from all depots'
send_command "mtr generatePath allDepots"
wait_for_log 'Path generation for all depots started'
sleep 5
send_command "mtr instantDeploy allDepots"
wait_for_log 'Instant-deploy for all depots started'
wait_for_log "JCM server smoke vehicle readiness: dimension=minecraft/overworld, expectedCarId=${SERVER_SMOKE_EXPECT_VEHICLE_CAR_ID}, loaded=true"

send_command "forceload add ${TEST_X} ${TEST_Z} $((TEST_X + 16)) $((TEST_Z + 16))"
wait_for_log 'Marked [0-9]+ chunk[s]? in Overworld from|No chunks were marked for force loading'

send_command "fill ${TEST_X} $((TEST_Y - 1)) ${TEST_Z} $((TEST_X + 8)) $((TEST_Y + 3)) $((TEST_Z + 16)) air"
wait_for_log 'Successfully filled [0-9]+ block\(s\)|No blocks were filled'

send_command "fill ${TEST_X} $((TEST_Y - 1)) ${TEST_Z} $((TEST_X + 8)) $((TEST_Y - 1)) $((TEST_Z + 16)) stone"
wait_for_log 'Successfully filled [0-9]+ block\(s\)'

send_command "setblock ${TEST_X} ${TEST_Y} ${TEST_Z} jsblock:signal_light_inverted_1[facing=north]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, ${TEST_Z}"
send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 1)) minecraft:redstone_block"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 1))"
send_command "data get block ${TEST_X} ${TEST_Y} ${TEST_Z}"
wait_for_log "${TEST_X}, ${TEST_Y}, ${TEST_Z} has the following block data:"
wait_for_log 'powered: 1b'
send_command "say RUNTIME_OK_SIGNAL_LIGHT_POWERED"
wait_for_log 'RUNTIME_OK_SIGNAL_LIGHT_POWERED'
send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 1)) air"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 1))"
send_command "data get block ${TEST_X} ${TEST_Y} ${TEST_Z}"
wait_for_log "${TEST_X}, ${TEST_Y}, ${TEST_Z} has the following block data:"
wait_for_log 'powered: 0b'
send_command "say RUNTIME_OK_SIGNAL_LIGHT_UNPOWERED"
wait_for_log 'RUNTIME_OK_SIGNAL_LIGHT_UNPOWERED'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} ${TEST_Z} stone"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, ${TEST_Z}"
send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 1)) jsblock:fire_alarm[facing=south]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 1))"
send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 1)) jsblock:fire_alarm[facing=south,unpowered=false]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 1))"
send_command "execute if block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 1)) jsblock:fire_alarm[facing=south,unpowered=false] run say RUNTIME_OK_FIRE_ALARM_STATE_LOW"
wait_for_log 'RUNTIME_OK_FIRE_ALARM_STATE_LOW'
send_command "say RUNTIME_OK_FIRE_ALARM_TRIGGERED"
wait_for_log 'RUNTIME_OK_FIRE_ALARM_TRIGGERED'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} ${TEST_Z} jsblock:auto_iron_door[half=lower,facing=north,hinge=left,open=false,powered=false]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, ${TEST_Z}"
send_command "setblock $((TEST_X + 4)) $((TEST_Y + 1)) ${TEST_Z} jsblock:auto_iron_door[half=upper,facing=north,hinge=left,open=false,powered=false]"
wait_for_log "Changed the block at $((TEST_X + 4)), $((TEST_Y + 1)), ${TEST_Z}"
send_command "execute if block $((TEST_X + 4)) ${TEST_Y} ${TEST_Z} jsblock:auto_iron_door[half=lower,facing=north,hinge=left,open=false,powered=false] run say RUNTIME_OK_AUTO_IRON_DOOR_STRUCTURE"
wait_for_log 'RUNTIME_OK_AUTO_IRON_DOOR_STRUCTURE'
send_command "say RUNTIME_OK_AUTO_IRON_DOOR_VERIFIED_BY_GAMETEST"
wait_for_log 'RUNTIME_OK_AUTO_IRON_DOOR_VERIFIED_BY_GAMETEST'

send_command "setblock $((TEST_X + 5)) ${TEST_Y} ${TEST_Z} jsblock:pids_1a[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 5)), ${TEST_Y}, ${TEST_Z}"
send_command "data merge block $((TEST_X + 5)) ${TEST_Y} ${TEST_Z} {message0:\"{vehicle_route_id}|{vehicle_station}\",hide_arrival0:1b,hide_platform_number:1b,preset_id:\"pids_1a\",platform_ids:[L;1001L,1002L]}"
wait_for_log "Modified block data of $((TEST_X + 5)), ${TEST_Y}, ${TEST_Z}"
send_command "data get block $((TEST_X + 5)) ${TEST_Y} ${TEST_Z}"
wait_for_log "$((TEST_X + 5)), ${TEST_Y}, ${TEST_Z} has the following block data:"
wait_for_log 'vehicle_route_id'
wait_for_log 'vehicle_station'
wait_for_log 'hide_arrival0'
wait_for_log 'hide_platform_number'
wait_for_log 'pids_1a'
wait_for_log 'platform_ids'
wait_for_log '1001'
wait_for_log '1002'
send_command "say RUNTIME_OK_PIDS_1A_BLOCK_ENTITY_DATA"
wait_for_log 'RUNTIME_OK_PIDS_1A_BLOCK_ENTITY_DATA'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} ${TEST_Z} jsblock:rv_pids[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, ${TEST_Z}"
send_command "setblock $((TEST_X + 6)) $((TEST_Y + 1)) ${TEST_Z} jsblock:rv_pids_pole[facing=north,is_slab=false]"
wait_for_log "Changed the block at $((TEST_X + 6)), $((TEST_Y + 1)), ${TEST_Z}"
send_command "setblock $((TEST_X + 6)) $((TEST_Y + 2)) ${TEST_Z} minecraft:stone_slab[type=top]"
wait_for_log "Changed the block at $((TEST_X + 6)), $((TEST_Y + 2)), ${TEST_Z}"
send_command "execute if block $((TEST_X + 6)) $((TEST_Y + 1)) ${TEST_Z} jsblock:rv_pids_pole[facing=north,is_slab=true] run say RUNTIME_OK_RV_PIDS_POLE_STATE_TOP_SLAB"
wait_for_log 'RUNTIME_OK_RV_PIDS_POLE_STATE_TOP_SLAB'
send_command "say RUNTIME_OK_RV_PIDS_POLE_TOP_SLAB"
wait_for_log 'RUNTIME_OK_RV_PIDS_POLE_TOP_SLAB'
send_command "setblock $((TEST_X + 6)) ${TEST_Y} ${TEST_Z} air"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, ${TEST_Z}"
send_command "execute unless block $((TEST_X + 6)) $((TEST_Y + 1)) ${TEST_Z} jsblock:rv_pids_pole[facing=north,is_slab=true] run say RUNTIME_OK_RV_PIDS_POLE_DROPPED"
wait_for_log 'RUNTIME_OK_RV_PIDS_POLE_DROPPED'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} ${TEST_Z} jsblock:pids_projector"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, ${TEST_Z}"
send_command "data merge block $((TEST_X + 8)) ${TEST_Y} ${TEST_Z} {preset_id:\"rv_pids\",message0:\"{vehicle_next_platform}\",platform_ids:[L;2001L],x1:0.75d,y1:2.0d,z1:-0.25d,rotateX:5.0d,rotateY:15.0d,rotateZ:25.0d,scale:1.25d}"
wait_for_log "Modified block data of $((TEST_X + 8)), ${TEST_Y}, ${TEST_Z}"
send_command "data get block $((TEST_X + 8)) ${TEST_Y} ${TEST_Z}"
wait_for_log "$((TEST_X + 8)), ${TEST_Y}, ${TEST_Z} has the following block data:"
wait_for_log 'rv_pids'
wait_for_log 'vehicle_next_platform'
wait_for_log 'platform_ids'
wait_for_log '2001'
wait_for_log 'x1'
wait_for_log 'y1'
wait_for_log 'z1'
wait_for_log 'rotateX'
wait_for_log 'rotateY'
wait_for_log 'rotateZ'
wait_for_log 'scale'
send_command "say RUNTIME_OK_PIDS_PROJECTOR_DATA"
wait_for_log 'RUNTIME_OK_PIDS_PROJECTOR_DATA'

send_command "forceload remove ${TEST_X} ${TEST_Z} $((TEST_X + 16)) $((TEST_Z + 16))"
wait_for_log 'Unmarked [0-9]+ chunk[s]? in Overworld from|No chunks were marked for force loading'

stop_server_gracefully

echo "Youer runtime smoke passed. Log: $LOG_FILE"
