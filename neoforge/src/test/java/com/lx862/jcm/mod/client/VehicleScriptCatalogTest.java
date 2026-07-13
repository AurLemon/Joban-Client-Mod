package com.lx862.jcm.mod.client;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

class VehicleScriptCatalogTest {

    @Test
    void mergesVehicleScriptIdsHiddenDisplayPartsAndPrefetchFlagsAcrossResourceStacks() {
        VehicleScriptCatalog.ResourceIndex index = VehicleScriptCatalog.loadFromJsonEntries(
                List.of(
                        """
                        {
                          "vehicles": [
                            {
                              "id": "train_a_cab_1",
                              "scriptId": "script_a",
                              "hideDisplayParts": true
                            }
                          ],
                          "vehicleScripts": [
                            {
                              "id": "script_a"
                            }
                          ]
                        }
                        """),
                List.of(
                        """
                        {
                          "vehicles": [
                            {
                              "id": "train_a_cab_1",
                              "scriptId": "script_override"
                            },
                            {
                              "id": "train_b_trailer",
                              "scriptId": "script_b"
                            }
                          ],
                          "vehicleScripts": [
                            {
                              "id": "script_override",
                              "skipDataPrefetching": true
                            },
                            {
                              "id": "script_b"
                            }
                          ]
                        }
                        """));

        assertEquals("script_override", index.vehicleScriptIds().get("train_a_cab_1"));
        assertFalse(index.vehicleScriptIds().containsKey("train_a"));
        assertEquals("script_b", index.vehicleScriptIds().get("train_b_trailer"));
        assertTrue(index.vehiclesWithHiddenDisplayParts().contains("train_a_cab_1"));
        assertFalse(index.vehiclesWithHiddenDisplayParts().contains("train_a"));
        assertFalse(index.vehiclesWithHiddenDisplayParts().contains("train_b"));
        assertTrue(index.prefetchedScriptIds().contains("script_a"));
        assertFalse(index.prefetchedScriptIds().contains("script_override"));
        assertTrue(index.prefetchedScriptIds().contains("script_b"));
    }

    @Test
    void mergesLegacyCustomTrainMappingsAcrossResourceStacks() {
        VehicleScriptCatalog.ResourceIndex index = VehicleScriptCatalog.loadFromJsonEntries(
                List.of(
                        """
                        {
                          "custom_trains": {
                            "legacy_a": {
                              "script_id": "legacy_script",
                              "hide_display_cube": true
                            }
                          }
                        }
                        """),
                List.of());

        assertEquals("legacy_script", index.vehicleScriptIds().get("mtr_custom_train_legacy_a"));
        assertEquals("legacy_script", index.vehicleScriptIds().get("mtr_custom_train_legacy_a_cab_3"));
        assertTrue(index.vehiclesWithHiddenDisplayParts().contains("mtr_custom_train_legacy_a"));
        assertTrue(index.vehiclesWithHiddenDisplayParts().contains("mtr_custom_train_legacy_a_trailer"));
        assertTrue(index.prefetchedScriptIds().contains("legacy_script"));
    }

    @Test
    void currentPendingMigrationResourcesMapSmokeScriptToRealMtrVehicleIds() throws IOException {
        String customResources = readResource("/assets/mtr/mtr_custom_resources.json");
        String pendingMigrationResources = readResource("/assets/mtr/mtr_custom_resources_pending_migration.json");

        VehicleScriptCatalog.ResourceIndex index = VehicleScriptCatalog.loadFromJsonEntries(
                List.of(customResources),
                List.of(pendingMigrationResources));

        assertEquals("jcm_runtime_smoke_vehicle_script", index.vehicleScriptIds().get("sp1900_cab_1"));
        assertEquals("jcm_runtime_smoke_vehicle_script", index.vehicleScriptIds().get("sp1900_cab_2"));
        assertEquals("jcm_runtime_smoke_vehicle_script", index.vehicleScriptIds().get("sp1900_trailer"));
        assertFalse(index.vehicleScriptIds().containsKey("sp1900_cab_1_cab_1"));
        assertFalse(index.prefetchedScriptIds().contains("jcm_runtime_smoke_vehicle_script"));
    }

    private static String readResource(String path) throws IOException {
        try (InputStream inputStream = VehicleScriptCatalogTest.class.getResourceAsStream(path)) {
            if (inputStream == null) {
                throw new IOException("Missing test resource: " + path);
            }
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }
}
