package com.lx862.jcm.mod.shared.vehicle;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;

public final class VehicleScriptResourceHelper {
    private static final String[] DEFAULT_VEHICLE_VARIANTS = {"_cab_1", "_cab_2", "_cab_3", "_trailer"};
    private static final String[] CONCRETE_VEHICLE_VARIANTS = {"_cab_1", "_cab_2", "_cab_3", "_trailer"};
    private static final String LEGACY_CUSTOM_TRAINS_KEY = "custom_trains";
    private static final String LEGACY_SCRIPT_ID_KEY = "script_id";
    private static final String LEGACY_HIDE_DISPLAY_CUBE_KEY = "hide_display_cube";
    private static final String LEGACY_SCRIPT_FILES_KEY = "script_files";
    private static final String LEGACY_SCRIPT_TEXTS_KEY = "script_texts";
    private static final String LEGACY_SCRIPT_FILES_CAMEL_KEY = "scriptFiles";
    private static final String LEGACY_SCRIPT_TEXTS_CAMEL_KEY = "scriptTexts";

    private VehicleScriptResourceHelper() {
    }

    public static VehicleScriptResourceIndex parseMtr4VehicleResources(JsonObject rootObject) {
        Map<String, String> vehicleScriptIds = new LinkedHashMap<>();
        Set<String> vehiclesWithHiddenDisplayParts = new LinkedHashSet<>();
        Set<String> forceLoadedScriptIds = new LinkedHashSet<>();
        Set<String> prefetchedScriptIds = new LinkedHashSet<>();

        JsonElement legacyVehiclesElement = rootObject.get(LEGACY_CUSTOM_TRAINS_KEY);
        if (legacyVehiclesElement != null && legacyVehiclesElement.isJsonObject()) {
            JsonObject legacyVehiclesObject = legacyVehiclesElement.getAsJsonObject();
            for (Map.Entry<String, JsonElement> vehicleEntry : legacyVehiclesObject.entrySet()) {
                JsonObject vehicleObject = vehicleEntry.getValue().getAsJsonObject();
                String baseVehicleId = "mtr_custom_train_" + vehicleEntry.getKey();
                String scriptId = resolveLegacyScriptId(vehicleObject, baseVehicleId);
                if (scriptId != null) {
                    registerVehicleVariants(vehicleScriptIds, baseVehicleId, scriptId);
                    prefetchedScriptIds.add(scriptId);
                }

                if (vehicleObject.has(LEGACY_HIDE_DISPLAY_CUBE_KEY) && vehicleObject.get(LEGACY_HIDE_DISPLAY_CUBE_KEY).getAsBoolean()) {
                    registerVehicleVariants(vehiclesWithHiddenDisplayParts, baseVehicleId);
                }
            }
        }

        JsonElement vehiclesElement = rootObject.get("vehicles");
        if (vehiclesElement != null && vehiclesElement.isJsonArray()) {
            JsonArray vehicleArray = vehiclesElement.getAsJsonArray();
            for (JsonElement vehicleEntry : vehicleArray) {
                JsonObject vehicleObject = vehicleEntry.getAsJsonObject();
                String baseVehicleId = vehicleObject.get("id").getAsString();

                if (vehicleObject.has("scriptId")) {
                    registerMtr4VehicleIds(vehicleScriptIds, baseVehicleId, vehicleObject.get("scriptId").getAsString());
                }

                if (vehicleObject.has("hideDisplayParts") && vehicleObject.get("hideDisplayParts").getAsBoolean()) {
                    registerMtr4VehicleIds(vehiclesWithHiddenDisplayParts, baseVehicleId);
                }
            }
        }

        JsonElement scriptsElement = rootObject.get("vehicleScripts");
        if (scriptsElement != null && scriptsElement.isJsonArray()) {
            JsonArray scriptArray = scriptsElement.getAsJsonArray();
            for (JsonElement scriptEntry : scriptArray) {
                JsonObject scriptObject = scriptEntry.getAsJsonObject();
                String scriptId = scriptObject.get("id").getAsString();
                if (scriptObject.has("forceLoad") && scriptObject.get("forceLoad").getAsBoolean()) {
                    forceLoadedScriptIds.add(scriptId);
                }
                if (!scriptObject.has("skipDataPrefetching")
                        || !scriptObject.get("skipDataPrefetching").getAsBoolean()) {
                    prefetchedScriptIds.add(scriptId);
                }
            }
        }

        return new VehicleScriptResourceIndex(
                vehicleScriptIds,
                vehiclesWithHiddenDisplayParts,
                forceLoadedScriptIds,
                prefetchedScriptIds);
    }

    private static String resolveLegacyScriptId(JsonObject vehicleObject, String baseVehicleId) {
        if (vehicleObject.has(LEGACY_SCRIPT_ID_KEY)) {
            return vehicleObject.get(LEGACY_SCRIPT_ID_KEY).getAsString();
        }

        if (hasLegacyInlineScripts(vehicleObject)) {
            return baseVehicleId;
        }

        return null;
    }

    private static boolean hasLegacyInlineScripts(JsonObject vehicleObject) {
        return vehicleObject.has(LEGACY_SCRIPT_FILES_KEY)
                || vehicleObject.has(LEGACY_SCRIPT_TEXTS_KEY)
                || vehicleObject.has(LEGACY_SCRIPT_FILES_CAMEL_KEY)
                || vehicleObject.has(LEGACY_SCRIPT_TEXTS_CAMEL_KEY);
    }

    private static void registerVehicleVariants(Map<String, String> vehicleScriptIds, String baseVehicleId, String scriptId) {
        for (String vehicleVariantId : expandVehicleVariantIds(baseVehicleId)) {
            vehicleScriptIds.put(vehicleVariantId, scriptId);
        }
    }

    private static void registerVehicleVariants(Set<String> vehicleIds, String baseVehicleId) {
        vehicleIds.addAll(expandVehicleVariantIds(baseVehicleId));
    }

    private static void registerMtr4VehicleIds(Map<String, String> vehicleScriptIds, String vehicleId, String scriptId) {
        for (String resolvedVehicleId : resolveMtr4VehicleIds(vehicleId)) {
            vehicleScriptIds.put(resolvedVehicleId, scriptId);
        }
    }

    private static void registerMtr4VehicleIds(Set<String> vehicleIds, String vehicleId) {
        vehicleIds.addAll(resolveMtr4VehicleIds(vehicleId));
    }

    private static Set<String> expandVehicleVariantIds(String baseVehicleId) {
        Set<String> vehicleVariantIds = new LinkedHashSet<>();
        vehicleVariantIds.add(baseVehicleId);
        for (String suffix : DEFAULT_VEHICLE_VARIANTS) {
            vehicleVariantIds.add(baseVehicleId + suffix);
        }
        return vehicleVariantIds;
    }

    private static Set<String> resolveMtr4VehicleIds(String vehicleId) {
        if (isConcreteVehicleVariantId(vehicleId)) {
            return Set.of(vehicleId);
        }
        return expandVehicleVariantIds(vehicleId);
    }

    private static boolean isConcreteVehicleVariantId(String vehicleId) {
        for (String suffix : CONCRETE_VEHICLE_VARIANTS) {
            if (vehicleId.endsWith(suffix)) {
                return true;
            }
        }
        return false;
    }

    public record VehicleScriptResourceIndex(
            Map<String, String> vehicleScriptIds,
            Set<String> vehiclesWithHiddenDisplayParts,
            Set<String> forceLoadedScriptIds,
            Set<String> prefetchedScriptIds) {
        public boolean shouldParseScript(String scriptId) {
            return forceLoadedScriptIds.contains(scriptId) || vehicleScriptIds.containsValue(scriptId);
        }

        public boolean shouldPrefetchData(String scriptId) {
            return prefetchedScriptIds.contains(scriptId);
        }
    }
}
