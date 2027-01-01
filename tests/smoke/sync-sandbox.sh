#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
SANDBOX_DIR="${SANDBOX_DIR:-$HOME/code/sandbox/Joban-Client-Mod}"
LOCK_FILE="${LOCK_FILE:-$HOME/.cache/jcm-sync-sandbox.lock}"
DEFAULT_SOURCE_DIR="$ROOT_DIR"

if [[ "$ROOT_DIR" == *"/code/sandbox/"* ]]; then
  CANDIDATE_SOURCE_DIR="${ROOT_DIR/\/code\/sandbox\//\/code\/}"
  if [[ -d "$CANDIDATE_SOURCE_DIR" && "$CANDIDATE_SOURCE_DIR" != "$ROOT_DIR" ]]; then
    DEFAULT_SOURCE_DIR="$CANDIDATE_SOURCE_DIR"
  fi
fi

SOURCE_DIR="${SOURCE_DIR:-$DEFAULT_SOURCE_DIR}"
DEFAULT_SERVER_JAR_SOURCE="$SOURCE_DIR/youer-1.21.1-cb6ddeab-server.jar"
if [[ ! -f "$DEFAULT_SERVER_JAR_SOURCE" && -f "$SOURCE_DIR/scripts/youer-1.21.1-cb6ddeab-server.jar" ]]; then
  DEFAULT_SERVER_JAR_SOURCE="$SOURCE_DIR/scripts/youer-1.21.1-cb6ddeab-server.jar"
fi
SERVER_JAR_SOURCE="${SERVER_JAR_SOURCE:-$DEFAULT_SERVER_JAR_SOURCE}"
SERVER_JAR_TARGET="${SERVER_JAR_TARGET:-$SANDBOX_DIR/server-smoke/server.jar}"
SOURCE_NEOFORGE_LIBS_DIR="${SOURCE_NEOFORGE_LIBS_DIR:-$SOURCE_DIR/neoforge/build/libs}"
SANDBOX_NEOFORGE_LIBS_DIR="${SANDBOX_NEOFORGE_LIBS_DIR:-$SANDBOX_DIR/neoforge/build/libs}"

mkdir -p "$SANDBOX_DIR"
mkdir -p "$(dirname "$LOCK_FILE")"
exec 9>"$LOCK_FILE"
flock 9

rsync -a --delete \
  --exclude '.git' \
  --exclude '.gradle/' \
  --exclude 'build/' \
  --exclude 'fabric/build/' \
  --exclude 'forge/build/' \
  --exclude 'neoforge/build/' \
  --exclude 'neoforge/run/' \
  --exclude 'rhino/build/' \
  --exclude 'server-smoke/' \
  "$SOURCE_DIR"/ "$SANDBOX_DIR"/

if [[ -d "$SOURCE_NEOFORGE_LIBS_DIR" ]]; then
  mkdir -p "$SANDBOX_NEOFORGE_LIBS_DIR"
  rsync -a --checksum --delete "$SOURCE_NEOFORGE_LIBS_DIR"/ "$SANDBOX_NEOFORGE_LIBS_DIR"/
fi

JCM_VERSION="$(sed -n 's/^mod_version=//p' "$SOURCE_DIR/gradle.properties")"
if [[ -f "$SANDBOX_NEOFORGE_LIBS_DIR/JCM-neoforge-${JCM_VERSION}+1.21.1.jar" ]]; then
  JCM_JAR="$SANDBOX_NEOFORGE_LIBS_DIR/JCM-neoforge-${JCM_VERSION}+1.21.1.jar" bash "$SANDBOX_DIR/tests/smoke/check-neoforge-jar-mixins.sh"
fi

if [[ -f "$SERVER_JAR_SOURCE" ]]; then
  mkdir -p "$(dirname "$SERVER_JAR_TARGET")"
  SERVER_JAR_TEMP="$(mktemp "$(dirname "$SERVER_JAR_TARGET")/server.jar.tmp.XXXXXX")"
  cp -f "$SERVER_JAR_SOURCE" "$SERVER_JAR_TEMP"
  mv -f "$SERVER_JAR_TEMP" "$SERVER_JAR_TARGET"
fi

chmod +x "$SANDBOX_DIR/gradlew" || true
chmod +x "$SANDBOX_DIR/tests/smoke/"*.sh || true
