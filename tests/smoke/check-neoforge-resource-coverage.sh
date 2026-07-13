#!/usr/bin/env bash
set -euo pipefail

ROOT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")/../.." && pwd)"
BLOCKS_FILE="$ROOT_DIR/neoforge/src/mod/java/com/lx862/jcm/mod/registry/JCMBlocks.java"
BLOCKSTATES_DIR="$ROOT_DIR/neoforge/src/main/resources/assets/jsblock/blockstates"
LOOT_DIR="$ROOT_DIR/neoforge/src/main/resources/data/jsblock/loot_tables/blocks"
RECIPES_DIR="$ROOT_DIR/neoforge/src/main/resources/data/jsblock/recipes"

require_path() {
  local path="$1"
  if [[ ! -e "$path" ]]; then
    echo "Missing required path: $path" >&2
    exit 1
  fi
}

require_path "$BLOCKS_FILE"
require_path "$BLOCKSTATES_DIR"
require_path "$LOOT_DIR"
require_path "$RECIPES_DIR"

mapfile -t registered_blocks < <(
  perl -ne 'print "$1\n" if /public static final DeferredBlock<Block>\s+[A-Z0-9_]+\s*=.*?"([a-z0-9_]+)"/' "$BLOCKS_FILE" | sort -u
)

mapfile -t blockstates < <(
  find "$BLOCKSTATES_DIR" -type f -name '*.json' -printf '%f\n' | sed 's/\.json$//' | sort -u
)

mapfile -t loot_tables < <(
  find "$LOOT_DIR" -type f -name '*.json' -printf '%f\n' | sed 's/\.json$//' | sort -u
)

mapfile -t recipes < <(
  find "$RECIPES_DIR" -type f -name '*.json' -printf '%f\n' | sed 's/\.json$//' | sort -u
)

if (( ${#registered_blocks[@]} == 0 )); then
  echo "No registered NeoForge mod blocks were found in $BLOCKS_FILE" >&2
  exit 1
fi

declare -A blockstate_lookup=()
for id in "${blockstates[@]}"; do
  blockstate_lookup["$id"]=1
done

missing_blockstates=()
for id in "${registered_blocks[@]}"; do
  if [[ -z "${blockstate_lookup[$id]:-}" ]]; then
    missing_blockstates+=("$id")
  fi
done

if (( ${#missing_blockstates[@]} > 0 )); then
  echo "Registered blocks missing blockstate JSON:" >&2
  printf ' - %s\n' "${missing_blockstates[@]}" >&2
  exit 1
fi

declare -A loot_lookup=()
for id in "${loot_tables[@]}"; do
  loot_lookup["$id"]=1
done

declare -A loot_exceptions=(
  [light_block]=1
)

missing_loot=()
for id in "${registered_blocks[@]}"; do
  if [[ -z "${loot_lookup[$id]:-}" && -z "${loot_exceptions[$id]:-}" ]]; then
    missing_loot+=("$id")
  fi
done

if (( ${#missing_loot[@]} > 0 )); then
  echo "Registered blocks missing loot table JSON:" >&2
  printf ' - %s\n' "${missing_loot[@]}" >&2
  exit 1
fi

declare -A recipe_lookup=()
for id in "${recipes[@]}"; do
  recipe_lookup["$id"]=1
done

declare -A recipe_exceptions=(
  [apg_door_drl]=1
  [helpline_hkwk]=1
  [light_block]=1
  [pids_projector]=1
  [station_name_standing]=1
)

missing_recipes=()
for id in "${registered_blocks[@]}"; do
  if [[ -z "${recipe_lookup[$id]:-}" && -z "${recipe_exceptions[$id]:-}" ]]; then
    missing_recipes+=("$id")
  fi
done

if (( ${#missing_recipes[@]} > 0 )); then
  echo "Registered blocks missing recipe JSON or documented recipe exception:" >&2
  printf ' - %s\n' "${missing_recipes[@]}" >&2
  exit 1
fi

echo "NeoForge resource coverage passed: ${#registered_blocks[@]} registered blocks, ${#blockstates[@]} blockstates, ${#loot_tables[@]} loot tables, ${#recipes[@]} recipes."
