#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
cd "$ROOT_DIR"

MODE="${1:-mod}"
if [[ $# -gt 0 ]]; then
  shift
fi

case "$MODE" in
  mod)
    bash ./gradlew :neoforge:test -Pminecraft_version=1.21.1 --no-daemon "$@"
    echo "NeoForge mod implementation tests passed."
    ;;
  compat)
    bash ./gradlew :neoforge:test \
      -Pminecraft_version=1.21.1 \
      -Pneoforge_source_set=compat \
      --tests com.lx862.jcm.mod.shared.vehicle.VehicleStopDisplayHelperTest \
      --tests com.lx862.jcm.mod.shared.vehicle.VehicleRouteResolutionHelperTest \
      --tests com.lx862.jcm.mod.shared.vehicle.VehicleScriptResourceHelperTest \
      --no-daemon \
      "$@"
    echo "NeoForge shared compatibility tests passed."
    ;;
  *)
    echo "Usage: $0 [mod|compat] [gradle args...]" >&2
    exit 1
    ;;
esac
