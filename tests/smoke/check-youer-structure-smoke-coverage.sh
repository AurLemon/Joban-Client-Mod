#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
BLOCKS_FILE="$ROOT_DIR/neoforge/src/mod/java/com/lx862/jcm/mod/registry/JCMBlocks.java"
SMOKE_FILE="$ROOT_DIR/tests/smoke/run-youer-server-structure-smoke.sh"

if [[ ! -f "$BLOCKS_FILE" ]]; then
  echo "Missing JCMBlocks registry file: $BLOCKS_FILE" >&2
  exit 1
fi

if [[ ! -f "$SMOKE_FILE" ]]; then
  echo "Missing Youer structure smoke script: $SMOKE_FILE" >&2
  exit 1
fi

mapfile -t registered_blocks < <(
  perl -ne 'print "$1\n" if /public static final DeferredBlock<Block>\s+[A-Z0-9_]+\s*=.*?"([a-z0-9_]+)"/' "$BLOCKS_FILE"
)

mapfile -t covered_blocks < <(
  perl -ne 'while (/jsblock:([a-z0-9_]+)/g) { print "$1\n" }' "$SMOKE_FILE" | sort -u
)

if (( ${#registered_blocks[@]} == 0 )); then
  echo "No registered NeoForge mod blocks were found in $BLOCKS_FILE" >&2
  exit 1
fi

declare -A covered_lookup=()
for block_id in "${covered_blocks[@]}"; do
  covered_lookup["$block_id"]=1
done

missing_blocks=()
for block_id in "${registered_blocks[@]}"; do
  if [[ -z "${covered_lookup[$block_id]:-}" ]]; then
    missing_blocks+=("$block_id")
  fi
done

echo "Registered NeoForge mod blocks: ${#registered_blocks[@]}"
echo "Unique block ids referenced by Youer structure smoke: ${#covered_blocks[@]}"

if (( ${#missing_blocks[@]} > 0 )); then
  echo "The following registered blocks are not covered by run-youer-server-structure-smoke.sh:" >&2
  printf ' - %s\n' "${missing_blocks[@]}" >&2
  exit 1
fi

echo "Youer structure smoke covers all registered NeoForge mod blocks."
