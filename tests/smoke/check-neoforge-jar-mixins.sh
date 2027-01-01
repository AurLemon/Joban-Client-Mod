#!/usr/bin/env bash
set -euo pipefail

SANDBOX_DIR="${SANDBOX_DIR:-$HOME/code/sandbox/Joban-Client-Mod}"
JCM_VERSION="$(sed -n 's/^mod_version=//p' "$(dirname "$0")/../../gradle.properties")"
JCM_JAR="${JCM_JAR:-$SANDBOX_DIR/neoforge/build/libs/JCM-neoforge-${JCM_VERSION}+1.21.1.jar}"

if [[ ! -f "$JCM_JAR" ]]; then
  echo "Missing JCM jar: $JCM_JAR" >&2
  echo "Build it first, for example: ./gradlew -Pminecraft_version=1.21.1 :neoforge:jar --no-daemon" >&2
  exit 1
fi

mapfile -t required_mixins <<'MIXINS'
compat.BlockStateParserMixin
modded.mtr.BlockEyecandyMixin
modded.mtr.BlockPIDSPoleMixin
modded.mtr.LegacyVehicleResourceSchemaMixin
modded.mtr.TicketSystemMixin
modded.mtr.VehicleExtensionMixin
modded.mtr.BuiltVehicleModelHolderMixin
modded.mtr.MainRendererMixin
modded.mtr.ModelPropertiesPartMixin
modded.mtr.RenderEyeCandyMixin
modded.mtr.RenderVehiclesMixin
modded.mtrpatch.CustomResourceToolsMixin
modded.mtrpatch.VehicleModelMixin
modded.mtrpatch.VehicleSelectorScreenMixin
MIXINS

mixins_json="$(unzip -p "$JCM_JAR" jsblock.mixins.json 2>/dev/null || true)"
if [[ -z "$mixins_json" ]]; then
  echo "JCM jar does not contain jsblock.mixins.json: $JCM_JAR" >&2
  exit 1
fi

missing_mixins=()
for mixin in "${required_mixins[@]}"; do
  if ! rg -Fq "\"$mixin\"" <<<"$mixins_json"; then
    missing_mixins+=("$mixin")
  fi
done

if (( ${#missing_mixins[@]} > 0 )); then
  echo "JCM jar is missing required NeoForge implementation mixins: $JCM_JAR" >&2
  printf ' - %s\n' "${missing_mixins[@]}" >&2
  echo "Rebuild the jar before syncing/running server smoke." >&2
  exit 1
fi

mapfile -t required_classes <<'CLASSES'
com/lx862/jcm/mixin/compat/BlockStateParserMixin.class
com/lx862/jcm/mixin/modded/mtr/BlockPIDSPoleMixin.class
com/lx862/jcm/mod/util/LegacyBlockIdMigration.class
CLASSES

jar_listing="$(jar tf "$JCM_JAR")"
missing_classes=()
for class_path in "${required_classes[@]}"; do
  if ! rg -Fq "$class_path" <<<"$jar_listing"; then
    missing_classes+=("$class_path")
  fi
done

if (( ${#missing_classes[@]} > 0 )); then
  echo "JCM jar mixin config is present, but required classes are missing: $JCM_JAR" >&2
  printf ' - %s\n' "${missing_classes[@]}" >&2
  exit 1
fi

echo "NeoForge jar mixin audit passed: $JCM_JAR"
