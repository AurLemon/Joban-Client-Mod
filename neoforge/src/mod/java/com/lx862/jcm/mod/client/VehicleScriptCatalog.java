package com.lx862.jcm.mod.client;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lx862.jcm.mod.shared.vehicle.VehicleScriptResourceHelper;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

public final class VehicleScriptCatalog {
    private static final JsonParser JSON_PARSER = new JsonParser();
    private static final String CUSTOM_RESOURCES_ID = "mtr:mtr_custom_resources.json";
    private static final String CUSTOM_RESOURCES_PENDING_MIGRATION_ID = "mtr:mtr_custom_resources_pending_migration.json";
    private static ResourceIndex resourceIndex = ResourceIndex.EMPTY;

    private VehicleScriptCatalog() {
    }

    public static String getVehicleScriptEntryId(String vehicleId) {
        return resourceIndex.vehicleScriptIds().getOrDefault(vehicleId, vehicleId);
    }

    public static boolean shouldHideDisplayParts(String vehicleId) {
        return resourceIndex.vehiclesWithHiddenDisplayParts().contains(vehicleId);
    }

    public static boolean shouldPrefetchVehicleData(String vehicleScriptId) {
        return resourceIndex.prefetchedScriptIds().contains(vehicleScriptId);
    }

    public static void invalidate() {
        resourceIndex = ResourceIndex.EMPTY;
    }

    public static void reload() {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getResourceManager() == null) {
            resourceIndex = ResourceIndex.EMPTY;
            return;
        }

        resourceIndex = loadFromResourceManager(
                minecraft.getResourceManager().getResourceStack(ResourceLocation.parse(CUSTOM_RESOURCES_ID)),
                minecraft.getResourceManager().getResourceStack(ResourceLocation.parse(CUSTOM_RESOURCES_PENDING_MIGRATION_ID)));
    }

    static ResourceIndex loadFromJsonEntries(Iterable<String> customResourcesJsonEntries, Iterable<String> pendingMigrationJsonEntries) {
        ResourceIndex merged = ResourceIndex.EMPTY;
        merged = merged.merge(parseJsonEntries(customResourcesJsonEntries));
        merged = merged.merge(parseJsonEntries(pendingMigrationJsonEntries));
        return merged;
    }

    private static ResourceIndex loadFromResourceManager(Iterable<Resource> customResources, Iterable<Resource> pendingMigrationResources) {
        try {
            ResourceIndex merged = ResourceIndex.EMPTY;
            merged = merged.merge(parseResourceEntries(customResources));
            merged = merged.merge(parseResourceEntries(pendingMigrationResources));
            return merged;
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load MTR vehicle script resources", exception);
        }
    }

    private static ResourceIndex parseResourceEntries(Iterable<Resource> resources) throws IOException {
        ResourceIndex merged = ResourceIndex.EMPTY;
        for (Resource resource : resources) {
            try (InputStream inputStream = resource.open();
                 InputStreamReader reader = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                JsonObject rootObject = JSON_PARSER.parse(reader).getAsJsonObject();
                merged = merged.merge(ResourceIndex.fromRootObject(rootObject));
            }
        }
        return merged;
    }

    private static ResourceIndex parseJsonEntries(Iterable<String> jsonEntries) {
        ResourceIndex merged = ResourceIndex.EMPTY;
        for (String jsonEntry : jsonEntries) {
            JsonObject rootObject = JSON_PARSER.parse(jsonEntry).getAsJsonObject();
            merged = merged.merge(ResourceIndex.fromRootObject(rootObject));
        }
        return merged;
    }

    record ResourceIndex(
            Map<String, String> vehicleScriptIds,
            Set<String> vehiclesWithHiddenDisplayParts,
            Set<String> prefetchedScriptIds) {
        private static final ResourceIndex EMPTY = new ResourceIndex(Map.of(), Set.of(), Set.of());

        ResourceIndex {
            vehicleScriptIds = Map.copyOf(vehicleScriptIds);
            vehiclesWithHiddenDisplayParts = Set.copyOf(vehiclesWithHiddenDisplayParts);
            prefetchedScriptIds = Set.copyOf(prefetchedScriptIds);
        }

        private static ResourceIndex fromRootObject(JsonObject rootObject) {
            VehicleScriptResourceHelper.VehicleScriptResourceIndex parsed =
                    VehicleScriptResourceHelper.parseMtr4VehicleResources(rootObject);
            return new ResourceIndex(
                    parsed.vehicleScriptIds(),
                    parsed.vehiclesWithHiddenDisplayParts(),
                    parsed.prefetchedScriptIds());
        }

        private ResourceIndex merge(ResourceIndex override) {
            if (override == EMPTY) {
                return this;
            }

            Map<String, String> mergedVehicleScriptIds = new LinkedHashMap<>(vehicleScriptIds);
            mergedVehicleScriptIds.putAll(override.vehicleScriptIds());

            Set<String> mergedHiddenDisplayParts = new LinkedHashSet<>(vehiclesWithHiddenDisplayParts);
            mergedHiddenDisplayParts.addAll(override.vehiclesWithHiddenDisplayParts());

            Set<String> mergedPrefetchedScriptIds = new LinkedHashSet<>(prefetchedScriptIds);
            mergedPrefetchedScriptIds.addAll(override.prefetchedScriptIds());

            return new ResourceIndex(mergedVehicleScriptIds, mergedHiddenDisplayParts, mergedPrefetchedScriptIds);
        }
    }
}
