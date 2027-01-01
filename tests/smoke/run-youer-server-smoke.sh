#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SANDBOX_DIR="${SANDBOX_DIR:-$HOME/code/sandbox/Joban-Client-Mod}"
SERVER_DIR="${SERVER_DIR:-$SANDBOX_DIR/server-smoke}"
RUNTIME_DIR="${RUNTIME_DIR:-$SERVER_DIR/runtime-main-$$}"
TIMEOUT_SECONDS="${TIMEOUT_SECONDS:-420}"
JAVA21_HOME_DEFAULT="$HOME/.gradle/jdks/eclipse_adoptium-21-amd64-linux.2"
JAVA_HOME="${JAVA21_HOME:-$JAVA21_HOME_DEFAULT}"
JAVA_BIN="$JAVA_HOME/bin/java"
SERVER_JAR="${SERVER_JAR:-server.jar}"
DEFAULT_SERVER_JAR_SOURCE="$ROOT_DIR/youer-1.21.1-cb6ddeab-server.jar"
if [[ ! -f "$DEFAULT_SERVER_JAR_SOURCE" && -f "$ROOT_DIR/scripts/youer-1.21.1-cb6ddeab-server.jar" ]]; then
  DEFAULT_SERVER_JAR_SOURCE="$ROOT_DIR/scripts/youer-1.21.1-cb6ddeab-server.jar"
fi
SERVER_JAR_SOURCE="${SERVER_JAR_SOURCE:-$DEFAULT_SERVER_JAR_SOURCE}"
SERVER_JAR_RUNTIME=""
LOG_FILE="$SERVER_DIR/smoke-server.log"
LEVEL_NAME="${LEVEL_NAME:-world-main-$$}"
JCM_VERSION="$(sed -n 's/^mod_version=//p' "$ROOT_DIR/gradle.properties")"
JCM_JAR="$SANDBOX_DIR/neoforge/build/libs/JCM-neoforge-${JCM_VERSION}+1.21.1.jar"
MTR_JAR_SOURCE="${MTR_JAR_SOURCE:-$HOME/.gradle/caches/modules-2/files-2.1/maven.modrinth/minecraft-transit-railway/NEOFORGE-4.1.0-beta.2+1.21.1/3c25af1f04b5a9178bafa505ffc2fd265525e60d/minecraft-transit-railway-NEOFORGE-4.1.0-beta.2+1.21.1.jar}"
MTR_JAR_TARGET="$SERVER_DIR/mods/$(basename "$MTR_JAR_SOURCE")"
JCM_JAR_TARGET="$SERVER_DIR/mods/$(basename "$JCM_JAR")"
TEST_X="${TEST_X:-0}"
TEST_Y="${TEST_Y:-100}"
TEST_Z="${TEST_Z:-0}"
SERVER_PORT="${SERVER_PORT:-25585}"
STEP_LINE=1

pick_free_port() {
  local port="${1:-25585}"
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

server_process_alive() {
  if [[ -n "${SERVER_PID:-}" ]] && kill -0 "$SERVER_PID" >/dev/null 2>&1; then
    return 0
  fi
  if [[ -n "${SERVER_JAR_RUNTIME:-}" ]] && pgrep -f "$SERVER_JAR_RUNTIME" >/dev/null 2>&1; then
    return 0
  fi
  return 1
}

cleanup_stale_runtime_processes() {
  local current_runtime_dir="$RUNTIME_DIR"
  mapfile -t stale_pids < <(pgrep -f "$SERVER_DIR/runtime-main-.*/server.jar" || true)
  local stale_dirs=()

  for pid in "${stale_pids[@]}"; do
    local cmdline
    cmdline="$(ps -p "$pid" -o args= 2>/dev/null || true)"
    if [[ -z "$cmdline" || "$cmdline" == *"$current_runtime_dir"* ]]; then
      continue
    fi
    stale_dirs+=("$(sed -n 's|.*-jar \([^ ]*runtime-main-[^/]*\)/server.jar.*|\1|p' <<<"$cmdline")")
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

require_file "$JAVA_BIN"
require_file "$JCM_JAR"
require_file "$MTR_JAR_SOURCE"
bash "$ROOT_DIR/tests/smoke/check-neoforge-jar-mixins.sh"

cleanup_stale_runtime_processes
SERVER_PORT="$(pick_free_port "$SERVER_PORT")"

echo "Using JCM jar: $JCM_JAR"
echo "Using server port: $SERVER_PORT"
unzip -p "$JCM_JAR" META-INF/neoforge.mods.toml | sed -n '1,24p'

mkdir -p "$SERVER_DIR"
if [[ ! -f "$SERVER_DIR/$SERVER_JAR" && -f "$SERVER_JAR_SOURCE" ]]; then
  copy_verified_file "$SERVER_JAR_SOURCE" "$SERVER_DIR/$SERVER_JAR"
fi
require_file "$SERVER_DIR/$SERVER_JAR"
rm -rf "$RUNTIME_DIR"
mkdir -p "$RUNTIME_DIR/mods"
SERVER_JAR_RUNTIME="$RUNTIME_DIR/$SERVER_JAR"
copy_verified_file "$SERVER_DIR/$SERVER_JAR" "$SERVER_JAR_RUNTIME"
JCM_JAR_TARGET="$RUNTIME_DIR/mods/$(basename "$JCM_JAR")"
MTR_JAR_TARGET="$RUNTIME_DIR/mods/$(basename "$MTR_JAR_SOURCE")"
copy_verified_file "$JCM_JAR" "$JCM_JAR_TARGET"
copy_verified_file "$MTR_JAR_SOURCE" "$MTR_JAR_TARGET"
printf 'eula=true\n' >"$RUNTIME_DIR/eula.txt"
cat >"$RUNTIME_DIR/server.properties" <<EOF
server-port=${SERVER_PORT}
online-mode=false
enable-rcon=false
enable-query=false
motd=JCM Smoke
level-name=${LEVEL_NAME}
EOF
rm -f "$LOG_FILE"

cd "$RUNTIME_DIR"
coproc SERVER_CONSOLE {
  env JAVA_HOME="$JAVA_HOME" PATH="$JAVA_HOME/bin:$PATH" \
    timeout --signal=TERM --kill-after=20s "${TIMEOUT_SECONDS}s" \
    "$JAVA_BIN" -jar "$SERVER_JAR_RUNTIME" nogui >"$LOG_FILE" 2>&1
}
SERVER_PID=$SERVER_CONSOLE_PID
exec {SERVER_INPUT_FD}>&"${SERVER_CONSOLE[1]}"

wait_for_log 'Done \([0-9.]+s\)! For help, type "help"'

send_command "forceload add ${TEST_X} ${TEST_Z} $((TEST_X + 16)) $((TEST_Z + 30))"
wait_for_log 'Marked [0-9]+ chunk[s]? in Overworld from|No chunks were marked for force loading'

send_command "fill ${TEST_X} $((TEST_Y - 1)) ${TEST_Z} $((TEST_X + 8)) $((TEST_Y + 2)) $((TEST_Z + 30)) air"
wait_for_log 'Successfully filled [0-9]+ block\(s\)|No blocks were filled'

send_command "fill ${TEST_X} $((TEST_Y - 1)) ${TEST_Z} $((TEST_X + 8)) $((TEST_Y - 1)) $((TEST_Z + 30)) stone"
wait_for_log 'Successfully filled [0-9]+ block\(s\)'

send_command "setblock ${TEST_X} ${TEST_Y} ${TEST_Z} jsblock:pids_1a[facing=north]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, ${TEST_Z}"

send_command "data get block ${TEST_X} ${TEST_Y} ${TEST_Z}"
wait_for_log "${TEST_X}, ${TEST_Y}, ${TEST_Z} has the following block data:"

send_command "data merge block ${TEST_X} ${TEST_Y} ${TEST_Z} {message0:\"HELLO|WORLD\",hide_arrival0:1b,hide_platform_number:1b}"
wait_for_log "Modified block data of ${TEST_X}, ${TEST_Y}, ${TEST_Z}"

send_command "data get block ${TEST_X} ${TEST_Y} ${TEST_Z}"
wait_for_log "${TEST_X}, ${TEST_Y}, ${TEST_Z} has the following block data:"
wait_for_log 'message0'
wait_for_log 'HELLO\|WORLD'
wait_for_log 'hide_arrival0'
wait_for_log 'hide_platform_number'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} ${TEST_Z} jsblock:pids_projector"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, ${TEST_Z}"

send_command "data merge block $((TEST_X + 2)) ${TEST_Y} ${TEST_Z} {preset_id:\"rv_pids\",x1:1.25d,y1:2.5d,z1:-0.5d,rotateX:10.0d,rotateY:20.0d,rotateZ:30.0d,scale:1.5d}"
wait_for_log "Modified block data of $((TEST_X + 2)), ${TEST_Y}, ${TEST_Z}"

send_command "data get block $((TEST_X + 2)) ${TEST_Y} ${TEST_Z}"
wait_for_log "$((TEST_X + 2)), ${TEST_Y}, ${TEST_Z} has the following block data:"
wait_for_log 'preset_id'
wait_for_log 'rv_pids'
wait_for_log 'rotateX'
wait_for_log 'scale'

send_command "setblock $((TEST_X + 3)) ${TEST_Y} ${TEST_Z} jsblock:sound_looper"
wait_for_log "Changed the block at $((TEST_X + 3)), ${TEST_Y}, ${TEST_Z}"

send_command "data merge block $((TEST_X + 3)) ${TEST_Y} ${TEST_Z} {sound_id:\"minecraft:block.note_block.bell\",sound_category:5,repeat_tick:40,volume:1.25f,need_redstone:0b,limit_range:1b,pos_1:0L,pos_2:0L}"
wait_for_log "Modified block data of $((TEST_X + 3)), ${TEST_Y}, ${TEST_Z}"

send_command "data get block $((TEST_X + 3)) ${TEST_Y} ${TEST_Z}"
wait_for_log "$((TEST_X + 3)), ${TEST_Y}, ${TEST_Z} has the following block data:"
wait_for_log 'sound_id'
wait_for_log 'note_block.bell'
wait_for_log 'repeat_tick'
wait_for_log 'limit_range'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} ${TEST_Z} jsblock:butterfly_light[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, ${TEST_Z}"

send_command "data merge block $((TEST_X + 4)) ${TEST_Y} ${TEST_Z} {seconds_to_blink:27}"
wait_for_log "Modified block data of $((TEST_X + 4)), ${TEST_Y}, ${TEST_Z}"

send_command "data get block $((TEST_X + 4)) ${TEST_Y} ${TEST_Z}"
wait_for_log "$((TEST_X + 4)), ${TEST_Y}, ${TEST_Z} has the following block data:"
wait_for_log 'seconds_to_blink'
wait_for_log '27'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 2)) stone"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 2))"

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 1)) jsblock:subsidy_machine[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 1))"

send_command "data merge block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 1)) {price_per_click:25,timeout:180}"
wait_for_log "Modified block data of $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 1))|Nothing changed\\. The specified properties already have these values"

send_command "data get block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 1))"
wait_for_log "$((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 1)) has the following block data:"
wait_for_log 'price_per_click'
wait_for_log '25'
wait_for_log 'timeout'
wait_for_log '180'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 4)) stone"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 4))"

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 3)) jsblock:operator_button[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 3))"

send_command "data merge block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 3)) {required_key0:0b,required_key1:1b,required_key2:0b,required_key3:1b}"
wait_for_log "Modified block data of $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 3))"

send_command "data get block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 3))"
wait_for_log "$((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 3)) has the following block data:"
wait_for_log 'required_key0'
wait_for_log 'required_key1'
wait_for_log 'required_key2'
wait_for_log 'required_key3'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} ${TEST_Z} jsblock:fare_saver[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, ${TEST_Z}"

send_command "data merge block $((TEST_X + 6)) ${TEST_Y} ${TEST_Z} {prefix:\"HK$\",discount:7}"
wait_for_log "Modified block data of $((TEST_X + 6)), ${TEST_Y}, ${TEST_Z}"

send_command "data get block $((TEST_X + 6)) ${TEST_Y} ${TEST_Z}"
wait_for_log "$((TEST_X + 6)), ${TEST_Y}, ${TEST_Z} has the following block data:"
wait_for_log 'prefix'
wait_for_log 'HK\$'
wait_for_log 'discount'
wait_for_log '7'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 2)) jsblock:lcd_pids[facing=north]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 2))"

send_command "data merge block ${TEST_X} ${TEST_Y} $((TEST_Z + 2)) {message0:\"LCD\",hide_arrival1:1b,hide_platform_number:1b,preset_id:\"lcd_pids\",platform_ids:[L;1L,2L]}"
wait_for_log "Modified block data of ${TEST_X}, ${TEST_Y}, $((TEST_Z + 2))"

send_command "data get block ${TEST_X} ${TEST_Y} $((TEST_Z + 2))"
wait_for_log "${TEST_X}, ${TEST_Y}, $((TEST_Z + 2)) has the following block data:"
wait_for_log 'message0'
wait_for_log 'LCD'
wait_for_log 'hide_arrival1'
wait_for_log 'hide_platform_number'
wait_for_log 'preset_id'
wait_for_log 'lcd_pids'
wait_for_log 'platform_ids'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 2)) jsblock:rv_pids[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 2))"

send_command "data merge block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 2)) {message0:\"RV\",hide_arrival2:1b,preset_id:\"rv_pids\",platform_ids:[L;3L]}"
wait_for_log "Modified block data of $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 2))"

send_command "data get block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 2))"
wait_for_log "$((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 2)) has the following block data:"
wait_for_log 'message0'
wait_for_log 'RV'
wait_for_log 'hide_arrival2'
wait_for_log 'preset_id'
wait_for_log 'rv_pids'
wait_for_log 'platform_ids'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 4)) jsblock:rv_pids_sil_1[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 4))"

send_command "data merge block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 4)) {message0:\"SIL1\",hide_arrival3:1b,preset_id:\"rv_pids\",platform_ids:[L;4L]}"
wait_for_log "Modified block data of $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 4))"

send_command "data get block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 4))"
wait_for_log "$((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 4)) has the following block data:"
wait_for_log 'message0'
wait_for_log 'SIL1'
wait_for_log 'hide_arrival3'
wait_for_log 'preset_id'
wait_for_log 'rv_pids'
wait_for_log 'platform_ids'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 2)) jsblock:rv_pids_sil_2[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 2))"

send_command "data merge block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 2)) {message0:\"SIL2\",hide_arrival0:1b,preset_id:\"rv_pids\",platform_ids:[L;5L]}"
wait_for_log "Modified block data of $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 2))"

send_command "data get block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 2))"
wait_for_log "$((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 2)) has the following block data:"
wait_for_log 'message0'
wait_for_log 'SIL2'
wait_for_log 'hide_arrival0'
wait_for_log 'preset_id'
wait_for_log 'rv_pids'
wait_for_log 'platform_ids'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} ${TEST_Z} jsblock:signal_light_inverted_1[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, ${TEST_Z}"

send_command "data merge block $((TEST_X + 8)) ${TEST_Y} ${TEST_Z} {powered:1b}"
wait_for_log "Modified block data of $((TEST_X + 8)), ${TEST_Y}, ${TEST_Z}|Nothing changed\\. The specified properties already have these values"

send_command "data get block $((TEST_X + 8)) ${TEST_Y} ${TEST_Z}"
wait_for_log "$((TEST_X + 8)), ${TEST_Y}, ${TEST_Z} has the following block data:"
wait_for_log 'powered'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 1)) jsblock:signal_light_red_1[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 1))"

send_command "data get block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 1))"
wait_for_log "$((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 1)) has the following block data:"
wait_for_log 'id'
wait_for_log 'signal_light_red_1'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 2)) jsblock:kcr_name_sign[facing=north,exit_on_left=true]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 2))"

send_command "data get block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 2))"
wait_for_log "$((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 2)) has the following block data:"
wait_for_log 'id'
wait_for_log 'kcr_name_sign'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 4)) jsblock:station_name_standing[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 4))"

send_command "data get block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 4))"
wait_for_log "$((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 4)) has the following block data:"
wait_for_log 'id'
wait_for_log 'station_name_tall_stand'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 6)) jsblock:signal_light_blue[facing=north]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 6))"

send_command "data get block ${TEST_X} ${TEST_Y} $((TEST_Z + 6))"
wait_for_log "${TEST_X}, ${TEST_Y}, $((TEST_Z + 6)) has the following block data:"
wait_for_log 'id'
wait_for_log 'signal_light_blue'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 6)) jsblock:signal_light_green[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 6))"

send_command "data get block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 6))"
wait_for_log "$((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 6)) has the following block data:"
wait_for_log 'id'
wait_for_log 'signal_light_green'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 6)) jsblock:departure_timer[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 6))"

send_command "data get block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 6))"
wait_for_log "$((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 6)) has the following block data:"
wait_for_log 'departure_timer'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 6)) jsblock:kcr_name_sign_station_color[facing=north,exit_on_left=false]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 6))"

send_command "data get block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 6))"
wait_for_log "$((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 6)) has the following block data:"
wait_for_log 'id'
wait_for_log 'kcr_name_sign_station_color'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 6)) jsblock:apg_glass_drl[facing=north,half=lower,side=left]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 6))"

send_command "data get block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 6))"
wait_for_log "$((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 6)) has the following block data:"
wait_for_log 'apg_glass_1'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 8)) jsblock:apg_door_drl[facing=north,half=lower,side=left]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 8))"

send_command "data get block ${TEST_X} ${TEST_Y} $((TEST_Z + 8))"
wait_for_log "${TEST_X}, ${TEST_Y}, $((TEST_Z + 8)) has the following block data:"
wait_for_log 'apg_door_1'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 12)) jsblock:bufferstop_1"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 12))"
send_command "execute if block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 12)) jsblock:buffer_stop run say SMOKE_OK_LEGACY_BUFFER_STOP"
wait_for_log 'SMOKE_OK_LEGACY_BUFFER_STOP'

send_command "setblock $((TEST_X + 5)) ${TEST_Y} $((TEST_Z + 12)) jsblock:faresaver_1[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 5)), ${TEST_Y}, $((TEST_Z + 12))"
send_command "execute if block $((TEST_X + 5)) ${TEST_Y} $((TEST_Z + 12)) jsblock:fare_saver[facing=north] run say SMOKE_OK_LEGACY_FARE_SAVER"
wait_for_log 'SMOKE_OK_LEGACY_FARE_SAVER'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 12)) jsblock:pids_lcd[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 12))"
send_command "execute if block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 12)) jsblock:lcd_pids[facing=north] run say SMOKE_OK_LEGACY_LCD_PIDS"
wait_for_log 'SMOKE_OK_LEGACY_LCD_PIDS'

send_command "setblock $((TEST_X + 7)) ${TEST_Y} $((TEST_Z + 12)) jsblock:pids_rv_sil[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 7)), ${TEST_Y}, $((TEST_Z + 12))"
send_command "execute if block $((TEST_X + 7)) ${TEST_Y} $((TEST_Z + 12)) jsblock:rv_pids_sil_1[facing=north] run say SMOKE_OK_LEGACY_RV_PIDS_SIL"
wait_for_log 'SMOKE_OK_LEGACY_RV_PIDS_SIL'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 12)) jsblock:station_name_tall_stand[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 12))"
send_command "execute if block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 12)) jsblock:station_name_standing[facing=north] run say SMOKE_OK_LEGACY_STATION_NAME"
wait_for_log 'SMOKE_OK_LEGACY_STATION_NAME'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 8)) jsblock:signal_light_inverted_2[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 8))"

send_command "data merge block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 8)) {powered:0b}"
wait_for_log "Modified block data of $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 8))|Nothing changed\\. The specified properties already have these values"

send_command "data get block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 8))"
wait_for_log "$((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 8)) has the following block data:"
wait_for_log 'signal_light_inverted_2'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 8)) jsblock:signal_light_red_2[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 8))"

send_command "data get block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 8))"
wait_for_log "$((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 8)) has the following block data:"
wait_for_log 'signal_light_red_2'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 8)) stone"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 8))"

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 9)) jsblock:kcr_enquiry_machine[facing=west]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 9))"

send_command "execute if block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 9)) jsblock:kcr_enquiry_machine[facing=west] run say SMOKE_OK_KCR_ENQUIRY"
wait_for_log 'SMOKE_OK_KCR_ENQUIRY'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 8)) jsblock:mtr_enquiry_machine[facing=north,half=lower]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 8))"

send_command "setblock $((TEST_X + 8)) $((TEST_Y + 1)) $((TEST_Z + 8)) jsblock:mtr_enquiry_machine[facing=north,half=upper]"
wait_for_log "Changed the block at $((TEST_X + 8)), $((TEST_Y + 1)), $((TEST_Z + 8))"

send_command "execute if block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 8)) jsblock:mtr_enquiry_machine[facing=north,half=lower] run say SMOKE_OK_MTR_ENQUIRY_LOWER"
wait_for_log 'SMOKE_OK_MTR_ENQUIRY_LOWER'

send_command "execute if block $((TEST_X + 8)) $((TEST_Y + 1)) $((TEST_Z + 8)) jsblock:mtr_enquiry_machine[facing=north,half=upper] run say SMOKE_OK_MTR_ENQUIRY_UPPER"
wait_for_log 'SMOKE_OK_MTR_ENQUIRY_UPPER'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 10)) jsblock:rv_enquiry_machine[facing=north,half=lower]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 10))"

send_command "setblock ${TEST_X} $((TEST_Y + 1)) $((TEST_Z + 10)) jsblock:rv_enquiry_machine[facing=north,half=upper]"
wait_for_log "Changed the block at ${TEST_X}, $((TEST_Y + 1)), $((TEST_Z + 10))"

send_command "execute if block ${TEST_X} ${TEST_Y} $((TEST_Z + 10)) jsblock:rv_enquiry_machine[facing=north,half=lower] run say SMOKE_OK_RV_ENQUIRY_LOWER"
wait_for_log 'SMOKE_OK_RV_ENQUIRY_LOWER'

send_command "execute if block ${TEST_X} $((TEST_Y + 1)) $((TEST_Z + 10)) jsblock:rv_enquiry_machine[facing=north,half=upper] run say SMOKE_OK_RV_ENQUIRY_UPPER"
wait_for_log 'SMOKE_OK_RV_ENQUIRY_UPPER'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 10)) jsblock:rv_pids_pole[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 10))"

send_command "execute if block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 10)) jsblock:rv_pids_pole[facing=north,is_slab=false] run say SMOKE_OK_RV_PIDS_POLE"
wait_for_log 'SMOKE_OK_RV_PIDS_POLE'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 11)) stone"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 11))"

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 10)) jsblock:mtr_enquiry_machine_wall[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 10))"

send_command "execute if block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 10)) jsblock:mtr_enquiry_machine_wall[facing=north] run say SMOKE_OK_MTR_ENQUIRY_WALL"
wait_for_log 'SMOKE_OK_MTR_ENQUIRY_WALL'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 10)) jsblock:auto_iron_door[facing=north,half=lower,hinge=left,open=false]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 10))"

send_command "setblock $((TEST_X + 6)) $((TEST_Y + 1)) $((TEST_Z + 10)) jsblock:auto_iron_door[facing=north,half=upper,hinge=left,open=false]"
wait_for_log "Changed the block at $((TEST_X + 6)), $((TEST_Y + 1)), $((TEST_Z + 10))"

send_command "data get block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 10))"
wait_for_log "$((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 10)) has the following block data:"
wait_for_log 'auto_iron_door'

send_command "execute if block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 10)) jsblock:auto_iron_door[facing=north,half=lower,hinge=left,open=false] run say SMOKE_OK_AUTO_IRON_DOOR_LOWER"
wait_for_log 'SMOKE_OK_AUTO_IRON_DOOR_LOWER'

send_command "execute if block $((TEST_X + 6)) $((TEST_Y + 1)) $((TEST_Z + 10)) jsblock:auto_iron_door[facing=north,half=upper,hinge=left,open=false] run say SMOKE_OK_AUTO_IRON_DOOR_UPPER"
wait_for_log 'SMOKE_OK_AUTO_IRON_DOOR_UPPER'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 10)) jsblock:thales_ticket_barrier_bare[facing=north,type=3,flipped=true]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 10))"

send_command "execute if block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 10)) jsblock:thales_ticket_barrier_bare[facing=north,type=3,flipped=true] run say SMOKE_OK_TICKET_BARRIER_BARE"
wait_for_log 'SMOKE_OK_TICKET_BARRIER_BARE'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 12)) jsblock:thales_ticket_barrier_entrance[facing=east,open=open_concessionary]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 12))"

send_command "execute if block ${TEST_X} ${TEST_Y} $((TEST_Z + 12)) jsblock:thales_ticket_barrier_entrance[facing=east,open=open_concessionary] run say SMOKE_OK_TICKET_BARRIER_ENTRANCE"
wait_for_log 'SMOKE_OK_TICKET_BARRIER_ENTRANCE'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 12)) jsblock:thales_ticket_barrier_exit[facing=west,open=pending]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 12))"

send_command "execute if block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 12)) jsblock:thales_ticket_barrier_exit[facing=west,open=pending] run say SMOKE_OK_TICKET_BARRIER_EXIT"
wait_for_log 'SMOKE_OK_TICKET_BARRIER_EXIT'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 12)) jsblock:buffer_stop[facing=south]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 12))"

send_command "execute if block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 12)) jsblock:buffer_stop[facing=south] run say SMOKE_OK_BUFFER_STOP"
wait_for_log 'SMOKE_OK_BUFFER_STOP'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 13)) stone"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 13))"

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 12)) jsblock:fire_alarm[facing=north,unpowered=true]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 12))"

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 12)) jsblock:fire_alarm[facing=north,unpowered=false]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 12))"

send_command "execute if block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 12)) jsblock:fire_alarm[facing=north,unpowered=false] run say SMOKE_OK_FIRE_ALARM"
wait_for_log 'SMOKE_OK_FIRE_ALARM'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 12)) jsblock:water_machine[facing=west,half=lower]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 12))"

send_command "setblock $((TEST_X + 8)) $((TEST_Y + 1)) $((TEST_Z + 12)) jsblock:water_machine[facing=west,half=upper]"
wait_for_log "Changed the block at $((TEST_X + 8)), $((TEST_Y + 1)), $((TEST_Z + 12))"

send_command "execute if block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 12)) jsblock:water_machine[facing=west,half=lower] run say SMOKE_OK_WATER_MACHINE_LOWER"
wait_for_log 'SMOKE_OK_WATER_MACHINE_LOWER'

send_command "execute if block $((TEST_X + 8)) $((TEST_Y + 1)) $((TEST_Z + 12)) jsblock:water_machine[facing=west,half=upper] run say SMOKE_OK_WATER_MACHINE_UPPER"
wait_for_log 'SMOKE_OK_WATER_MACHINE_UPPER'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 14)) jsblock:mtr_stairs[facing=east,half=top,shape=straight]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 14))"

send_command "execute if block ${TEST_X} ${TEST_Y} $((TEST_Z + 14)) jsblock:mtr_stairs[facing=east,half=top,shape=straight] run say SMOKE_OK_MTR_STAIRS"
wait_for_log 'SMOKE_OK_MTR_STAIRS'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 14)) jsblock:light_lantern[facing=west]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 14))"

send_command "execute if block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 14)) jsblock:light_lantern[facing=west] run say SMOKE_OK_LIGHT_LANTERN"
wait_for_log 'SMOKE_OK_LIGHT_LANTERN'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 14)) jsblock:spot_lamp[ceiling=false]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 14))"

send_command "execute if block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 14)) jsblock:spot_lamp[ceiling=false] run say SMOKE_OK_SPOT_LAMP"
wait_for_log 'SMOKE_OK_SPOT_LAMP'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 14)) jsblock:ceiling_slanted[facing=east]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 14))"

send_command "execute if block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 14)) jsblock:ceiling_slanted[facing=east] run say SMOKE_OK_CEILING_SLANTED"
wait_for_log 'SMOKE_OK_CEILING_SLANTED'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 14)) jsblock:circle_wall_1[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 14))"

send_command "execute if block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 14)) jsblock:circle_wall_1[facing=north] run say SMOKE_OK_CIRCLE_WALL_1"
wait_for_log 'SMOKE_OK_CIRCLE_WALL_1'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 16)) jsblock:circle_wall_2[facing=east]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 16))"

send_command "execute if block ${TEST_X} ${TEST_Y} $((TEST_Z + 16)) jsblock:circle_wall_2[facing=east] run say SMOKE_OK_CIRCLE_WALL_2"
wait_for_log 'SMOKE_OK_CIRCLE_WALL_2'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 16)) jsblock:circle_wall_3[facing=south]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 16))"

send_command "execute if block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 16)) jsblock:circle_wall_3[facing=south] run say SMOKE_OK_CIRCLE_WALL_3"
wait_for_log 'SMOKE_OK_CIRCLE_WALL_3'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 16)) jsblock:circle_wall_4[facing=west]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 16))"

send_command "execute if block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 16)) jsblock:circle_wall_4[facing=west] run say SMOKE_OK_CIRCLE_WALL_4"
wait_for_log 'SMOKE_OK_CIRCLE_WALL_4'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 16)) jsblock:circle_wall_5[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 16))"

send_command "execute if block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 16)) jsblock:circle_wall_5[facing=north] run say SMOKE_OK_CIRCLE_WALL_5"
wait_for_log 'SMOKE_OK_CIRCLE_WALL_5'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 16)) jsblock:circle_wall_6[facing=east]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 16))"

send_command "execute if block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 16)) jsblock:circle_wall_6[facing=east] run say SMOKE_OK_CIRCLE_WALL_6"
wait_for_log 'SMOKE_OK_CIRCLE_WALL_6'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 18)) jsblock:circle_wall_7[facing=south]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 18))"

send_command "execute if block ${TEST_X} ${TEST_Y} $((TEST_Z + 18)) jsblock:circle_wall_7[facing=south] run say SMOKE_OK_CIRCLE_WALL_7"
wait_for_log 'SMOKE_OK_CIRCLE_WALL_7'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 18)) jsblock:exit_sign_even[facing=west,left=true]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 18))"

send_command "execute if block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 18)) jsblock:exit_sign_even[facing=west,left=true] run say SMOKE_OK_EXIT_SIGN_EVEN"
wait_for_log 'SMOKE_OK_EXIT_SIGN_EVEN'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 18)) jsblock:exit_sign_odd[facing=north]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 18))"

send_command "execute if block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 18)) jsblock:exit_sign_odd[facing=north] run say SMOKE_OK_EXIT_SIGN_ODD"
wait_for_log 'SMOKE_OK_EXIT_SIGN_ODD'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 18)) jsblock:helpline_1[facing=east]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 18))"

send_command "execute if block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 18)) jsblock:helpline_1[facing=east] run say SMOKE_OK_HELPLINE_1"
wait_for_log 'SMOKE_OK_HELPLINE_1'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 18)) jsblock:helpline_2[facing=south]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 18))"

send_command "execute if block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 18)) jsblock:helpline_2[facing=south] run say SMOKE_OK_HELPLINE_2"
wait_for_log 'SMOKE_OK_HELPLINE_2'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 20)) jsblock:helpline_hkwk[facing=west]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 20))"

send_command "execute if block ${TEST_X} ${TEST_Y} $((TEST_Z + 20)) jsblock:helpline_hkwk[facing=west] run say SMOKE_OK_HELPLINE_HKWK"
wait_for_log 'SMOKE_OK_HELPLINE_HKWK'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 20)) jsblock:station_ceiling_wrl[facing=north,left=true]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 20))"

send_command "execute if block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 20)) jsblock:station_ceiling_wrl[facing=north,left=true] run say SMOKE_OK_STATION_CEILING_WRL"
wait_for_log 'SMOKE_OK_STATION_CEILING_WRL'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 20)) jsblock:station_ceiling_wrl_pole[facing=east,left=true,is_slab=false]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 20))"

send_command "execute if block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 20)) jsblock:station_ceiling_wrl_pole[facing=east,left=true,is_slab=false] run say SMOKE_OK_STATION_CEILING_WRL_POLE"
wait_for_log 'SMOKE_OK_STATION_CEILING_WRL_POLE'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 20)) jsblock:station_ceiling_wrl_single[facing=south]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 20))"

send_command "execute if block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 20)) jsblock:station_ceiling_wrl_single[facing=south] run say SMOKE_OK_STATION_CEILING_WRL_SINGLE"
wait_for_log 'SMOKE_OK_STATION_CEILING_WRL_SINGLE'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 20)) jsblock:station_ceiling_wrl_single_pole[facing=west,is_slab=false]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 20))"

send_command "execute if block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 20)) jsblock:station_ceiling_wrl_single_pole[facing=west,is_slab=false] run say SMOKE_OK_STATION_CEILING_WRL_SINGLE_POLE"
wait_for_log 'SMOKE_OK_STATION_CEILING_WRL_SINGLE_POLE'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 22)) jsblock:station_ceiling_wrl_single_station_color[facing=north]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 22))"

send_command "execute if block ${TEST_X} ${TEST_Y} $((TEST_Z + 22)) jsblock:station_ceiling_wrl_single_station_color[facing=north] run say SMOKE_OK_STATION_CEILING_WRL_SINGLE_STATION_COLOR"
wait_for_log 'SMOKE_OK_STATION_CEILING_WRL_SINGLE_STATION_COLOR'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 22)) jsblock:station_ceiling_wrl_station_color[facing=east,left=true]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 22))"

send_command "execute if block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 22)) jsblock:station_ceiling_wrl_station_color[facing=east,left=true] run say SMOKE_OK_STATION_CEILING_WRL_STATION_COLOR"
wait_for_log 'SMOKE_OK_STATION_CEILING_WRL_STATION_COLOR'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 24)) jsblock:apg_glass_end_drl[facing=north,half=lower,side=middle]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 24))"

send_command "execute if block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 24)) jsblock:apg_glass_end_drl[facing=north,half=lower,side=middle] run say SMOKE_OK_APG_GLASS_END_DRL"
wait_for_log 'SMOKE_OK_APG_GLASS_END_DRL'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 24)) jsblock:departure_pole[facing=west]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 24))"

send_command "execute if block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 24)) jsblock:departure_pole[facing=west] run say SMOKE_OK_DEPARTURE_POLE"
wait_for_log 'SMOKE_OK_DEPARTURE_POLE'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 24)) jsblock:helpline_standing[facing=north,third=lower]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 24))"
send_command "setblock $((TEST_X + 8)) $((TEST_Y + 1)) $((TEST_Z + 24)) jsblock:helpline_standing[facing=north,third=middle]"
wait_for_log "Changed the block at $((TEST_X + 8)), $((TEST_Y + 1)), $((TEST_Z + 24))"
send_command "setblock $((TEST_X + 8)) $((TEST_Y + 2)) $((TEST_Z + 24)) jsblock:helpline_standing[facing=north,third=upper]"
wait_for_log "Changed the block at $((TEST_X + 8)), $((TEST_Y + 2)), $((TEST_Z + 24))"

send_command "execute if block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 24)) jsblock:helpline_standing[facing=north,third=lower] run say SMOKE_OK_HELPLINE_STANDING_LOWER"
wait_for_log 'SMOKE_OK_HELPLINE_STANDING_LOWER'
send_command "execute if block $((TEST_X + 8)) $((TEST_Y + 1)) $((TEST_Z + 24)) jsblock:helpline_standing[facing=north,third=middle] run say SMOKE_OK_HELPLINE_STANDING_MIDDLE"
wait_for_log 'SMOKE_OK_HELPLINE_STANDING_MIDDLE'
send_command "execute if block $((TEST_X + 8)) $((TEST_Y + 2)) $((TEST_Z + 24)) jsblock:helpline_standing[facing=north,third=upper] run say SMOKE_OK_HELPLINE_STANDING_UPPER"
wait_for_log 'SMOKE_OK_HELPLINE_STANDING_UPPER'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 26)) jsblock:helpline_standing_eal[facing=east,half=lower]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 26))"
send_command "setblock ${TEST_X} $((TEST_Y + 1)) $((TEST_Z + 26)) jsblock:helpline_standing_eal[facing=east,half=upper]"
wait_for_log "Changed the block at ${TEST_X}, $((TEST_Y + 1)), $((TEST_Z + 26))"

send_command "execute if block ${TEST_X} ${TEST_Y} $((TEST_Z + 26)) jsblock:helpline_standing_eal[facing=east,half=lower] run say SMOKE_OK_HELPLINE_STANDING_EAL_LOWER"
wait_for_log 'SMOKE_OK_HELPLINE_STANDING_EAL_LOWER'
send_command "execute if block ${TEST_X} $((TEST_Y + 1)) $((TEST_Z + 26)) jsblock:helpline_standing_eal[facing=east,half=upper] run say SMOKE_OK_HELPLINE_STANDING_EAL_UPPER"
wait_for_log 'SMOKE_OK_HELPLINE_STANDING_EAL_UPPER'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 26)) jsblock:helpline_standing_tkl[facing=south,third=lower]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 26))"
send_command "setblock $((TEST_X + 2)) $((TEST_Y + 1)) $((TEST_Z + 26)) jsblock:helpline_standing_tkl[facing=south,third=middle]"
wait_for_log "Changed the block at $((TEST_X + 2)), $((TEST_Y + 1)), $((TEST_Z + 26))"
send_command "setblock $((TEST_X + 2)) $((TEST_Y + 2)) $((TEST_Z + 26)) jsblock:helpline_standing_tkl[facing=south,third=upper]"
wait_for_log "Changed the block at $((TEST_X + 2)), $((TEST_Y + 2)), $((TEST_Z + 26))"

send_command "execute if block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 26)) jsblock:helpline_standing_tkl[facing=south,third=lower] run say SMOKE_OK_HELPLINE_STANDING_TKL_LOWER"
wait_for_log 'SMOKE_OK_HELPLINE_STANDING_TKL_LOWER'
send_command "execute if block $((TEST_X + 2)) $((TEST_Y + 1)) $((TEST_Z + 26)) jsblock:helpline_standing_tkl[facing=south,third=middle] run say SMOKE_OK_HELPLINE_STANDING_TKL_MIDDLE"
wait_for_log 'SMOKE_OK_HELPLINE_STANDING_TKL_MIDDLE'
send_command "execute if block $((TEST_X + 2)) $((TEST_Y + 2)) $((TEST_Z + 26)) jsblock:helpline_standing_tkl[facing=south,third=upper] run say SMOKE_OK_HELPLINE_STANDING_TKL_UPPER"
wait_for_log 'SMOKE_OK_HELPLINE_STANDING_TKL_UPPER'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 26)) jsblock:kcr_emg_stop_sign[facing=west,right=true]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 26))"

send_command "execute if block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 26)) jsblock:kcr_emg_stop_sign[facing=west,right=true] run say SMOKE_OK_KCR_EMG_STOP_SIGN"
wait_for_log 'SMOKE_OK_KCR_EMG_STOP_SIGN'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 26)) jsblock:kcr_trespass_sign[facing=north,left=true]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 26))"

send_command "execute if block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 26)) jsblock:kcr_trespass_sign[facing=north,left=true] run say SMOKE_OK_KCR_TRESPASS_SIGN"
wait_for_log 'SMOKE_OK_KCR_TRESPASS_SIGN'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 26)) jsblock:light_block[light_level=7]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 26))"

send_command "execute if block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 26)) jsblock:light_block[light_level=7] run say SMOKE_OK_LIGHT_BLOCK"
wait_for_log 'SMOKE_OK_LIGHT_BLOCK'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 28)) jsblock:lrt_inter_car_barrier_left[facing=east]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 28))"

send_command "execute if block ${TEST_X} ${TEST_Y} $((TEST_Z + 28)) jsblock:lrt_inter_car_barrier_left[facing=east] run say SMOKE_OK_LRT_INTER_CAR_BARRIER_LEFT"
wait_for_log 'SMOKE_OK_LRT_INTER_CAR_BARRIER_LEFT'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 28)) jsblock:lrt_inter_car_barrier_middle[facing=south]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 28))"

send_command "execute if block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 28)) jsblock:lrt_inter_car_barrier_middle[facing=south] run say SMOKE_OK_LRT_INTER_CAR_BARRIER_MIDDLE"
wait_for_log 'SMOKE_OK_LRT_INTER_CAR_BARRIER_MIDDLE'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 28)) jsblock:lrt_inter_car_barrier_right[facing=west]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 28))"

send_command "execute if block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 28)) jsblock:lrt_inter_car_barrier_right[facing=west] run say SMOKE_OK_LRT_INTER_CAR_BARRIER_RIGHT"
wait_for_log 'SMOKE_OK_LRT_INTER_CAR_BARRIER_RIGHT'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 28)) jsblock:lrt_trespass_sign[facing=north,half=lower]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 28))"
send_command "setblock $((TEST_X + 6)) $((TEST_Y + 1)) $((TEST_Z + 28)) jsblock:lrt_trespass_sign[facing=north,half=upper]"
wait_for_log "Changed the block at $((TEST_X + 6)), $((TEST_Y + 1)), $((TEST_Z + 28))"

send_command "execute if block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 28)) jsblock:lrt_trespass_sign[facing=north,half=lower] run say SMOKE_OK_LRT_TRESPASS_SIGN_LOWER"
wait_for_log 'SMOKE_OK_LRT_TRESPASS_SIGN_LOWER'
send_command "execute if block $((TEST_X + 6)) $((TEST_Y + 1)) $((TEST_Z + 28)) jsblock:lrt_trespass_sign[facing=north,half=upper] run say SMOKE_OK_LRT_TRESPASS_SIGN_UPPER"
wait_for_log 'SMOKE_OK_LRT_TRESPASS_SIGN_UPPER'

send_command "setblock $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 28)) jsblock:mtr_trespass_sign[facing=east,left=true]"
wait_for_log "Changed the block at $((TEST_X + 8)), ${TEST_Y}, $((TEST_Z + 28))"

send_command "execute if block $((TEST_X + 8)) ${TEST_Y} $((TEST_Z + 28)) jsblock:mtr_trespass_sign[facing=east,left=true] run say SMOKE_OK_MTR_TRESPASS_SIGN"
wait_for_log 'SMOKE_OK_MTR_TRESPASS_SIGN'

send_command "setblock ${TEST_X} ${TEST_Y} $((TEST_Z + 30)) jsblock:sil_emg_stop_button[facing=west,third=lower]"
wait_for_log "Changed the block at ${TEST_X}, ${TEST_Y}, $((TEST_Z + 30))"
send_command "setblock ${TEST_X} $((TEST_Y + 1)) $((TEST_Z + 30)) jsblock:sil_emg_stop_button[facing=west,third=middle]"
wait_for_log "Changed the block at ${TEST_X}, $((TEST_Y + 1)), $((TEST_Z + 30))"
send_command "setblock ${TEST_X} $((TEST_Y + 2)) $((TEST_Z + 30)) jsblock:sil_emg_stop_button[facing=west,third=upper]"
wait_for_log "Changed the block at ${TEST_X}, $((TEST_Y + 2)), $((TEST_Z + 30))"

send_command "execute if block ${TEST_X} ${TEST_Y} $((TEST_Z + 30)) jsblock:sil_emg_stop_button[facing=west,third=lower] run say SMOKE_OK_SIL_EMG_STOP_BUTTON_LOWER"
wait_for_log 'SMOKE_OK_SIL_EMG_STOP_BUTTON_LOWER'
send_command "execute if block ${TEST_X} $((TEST_Y + 1)) $((TEST_Z + 30)) jsblock:sil_emg_stop_button[facing=west,third=middle] run say SMOKE_OK_SIL_EMG_STOP_BUTTON_MIDDLE"
wait_for_log 'SMOKE_OK_SIL_EMG_STOP_BUTTON_MIDDLE'
send_command "execute if block ${TEST_X} $((TEST_Y + 2)) $((TEST_Z + 30)) jsblock:sil_emg_stop_button[facing=west,third=upper] run say SMOKE_OK_SIL_EMG_STOP_BUTTON_UPPER"
wait_for_log 'SMOKE_OK_SIL_EMG_STOP_BUTTON_UPPER'

send_command "setblock $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 30)) jsblock:tcl_emg_stop_button[facing=south]"
wait_for_log "Changed the block at $((TEST_X + 2)), ${TEST_Y}, $((TEST_Z + 30))"

send_command "execute if block $((TEST_X + 2)) ${TEST_Y} $((TEST_Z + 30)) jsblock:tcl_emg_stop_button[facing=south] run say SMOKE_OK_TCL_EMG_STOP_BUTTON"
wait_for_log 'SMOKE_OK_TCL_EMG_STOP_BUTTON'

send_command "setblock $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 30)) jsblock:tml_emg_stop_button[facing=north,third=lower]"
wait_for_log "Changed the block at $((TEST_X + 4)), ${TEST_Y}, $((TEST_Z + 30))"
send_command "setblock $((TEST_X + 4)) $((TEST_Y + 1)) $((TEST_Z + 30)) jsblock:tml_emg_stop_button[facing=north,third=middle]"
wait_for_log "Changed the block at $((TEST_X + 4)), $((TEST_Y + 1)), $((TEST_Z + 30))"
send_command "setblock $((TEST_X + 4)) $((TEST_Y + 2)) $((TEST_Z + 30)) jsblock:tml_emg_stop_button[facing=north,third=upper]"
wait_for_log "Changed the block at $((TEST_X + 4)), $((TEST_Y + 2)), $((TEST_Z + 30))"

send_command "execute if block $((TEST_X + 4)) ${TEST_Y} $((TEST_Z + 30)) jsblock:tml_emg_stop_button[facing=north,third=lower] run say SMOKE_OK_TML_EMG_STOP_BUTTON_LOWER"
wait_for_log 'SMOKE_OK_TML_EMG_STOP_BUTTON_LOWER'
send_command "execute if block $((TEST_X + 4)) $((TEST_Y + 1)) $((TEST_Z + 30)) jsblock:tml_emg_stop_button[facing=north,third=middle] run say SMOKE_OK_TML_EMG_STOP_BUTTON_MIDDLE"
wait_for_log 'SMOKE_OK_TML_EMG_STOP_BUTTON_MIDDLE'
send_command "execute if block $((TEST_X + 4)) $((TEST_Y + 2)) $((TEST_Z + 30)) jsblock:tml_emg_stop_button[facing=north,third=upper] run say SMOKE_OK_TML_EMG_STOP_BUTTON_UPPER"
wait_for_log 'SMOKE_OK_TML_EMG_STOP_BUTTON_UPPER'

send_command "setblock $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 30)) jsblock:train_model_e44[facing=west,left=true]"
wait_for_log "Changed the block at $((TEST_X + 6)), ${TEST_Y}, $((TEST_Z + 30))"

send_command "execute if block $((TEST_X + 6)) ${TEST_Y} $((TEST_Z + 30)) jsblock:train_model_e44[facing=west,left=true] run say SMOKE_OK_TRAIN_MODEL_E44"
wait_for_log 'SMOKE_OK_TRAIN_MODEL_E44'

send_command "forceload remove ${TEST_X} ${TEST_Z} $((TEST_X + 16)) $((TEST_Z + 30))"
wait_for_log 'Unmarked [0-9]+ chunk[s]? in Overworld from|No chunks were marked for force loading'

send_command 'stop'
wait "$SERVER_PID"
SERVER_PID=""

echo "Youer server smoke passed. Log: $LOG_FILE"
