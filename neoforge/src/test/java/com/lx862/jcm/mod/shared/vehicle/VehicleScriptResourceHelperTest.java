package com.lx862.jcm.mod.shared.vehicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.junit.jupiter.api.Test;

class VehicleScriptResourceHelperTest {

    @Test
    void parsesReferencedVehicleScriptsAndHiddenDisplayFlags() {
        JsonObject rootObject = JsonParser.parseString("""
                {
                  "vehicles": [
                    {
                      "id": "train_a_cab_1",
                      "scriptId": "script_a",
                      "hideDisplayParts": true
                    },
                    {
                      "id": "train_b"
                    }
                  ],
                  "vehicleScripts": [
                    { "id": "script_a" },
                    { "id": "script_b", "forceLoad": true }
                  ]
                }
                """).getAsJsonObject();

        VehicleScriptResourceHelper.VehicleScriptResourceIndex index =
                VehicleScriptResourceHelper.parseMtr4VehicleResources(rootObject);

        assertEquals("script_a", index.vehicleScriptIds().get("train_a_cab_1"));
        assertFalse(index.vehicleScriptIds().containsKey("train_a"));
        assertFalse(index.vehicleScriptIds().containsKey("train_a_cab_2"));
        assertFalse(index.vehicleScriptIds().containsKey("train_a_cab_1_cab_2"));
        assertFalse(index.vehicleScriptIds().containsKey("train_b"));
        assertFalse(index.vehiclesWithHiddenDisplayParts().contains("train_a"));
        assertTrue(index.vehiclesWithHiddenDisplayParts().contains("train_a_cab_1"));
        assertFalse(index.vehiclesWithHiddenDisplayParts().contains("train_a_cab_2"));
        assertFalse(index.vehiclesWithHiddenDisplayParts().contains("train_b"));
        assertTrue(index.shouldParseScript("script_a"));
        assertTrue(index.shouldParseScript("script_b"));
        assertFalse(index.shouldParseScript("script_missing"));
        assertTrue(index.shouldPrefetchData("script_a"));
        assertTrue(index.shouldPrefetchData("script_b"));
    }

    @Test
    void expandsFamilyLevelMtr4VehicleIdsWhenVariantSuffixIsNotSpecified() {
        JsonObject rootObject = JsonParser.parseString("""
                {
                  "vehicles": [
                    { "id": "train_family", "scriptId": "script_family" }
                  ]
                }
                """).getAsJsonObject();

        VehicleScriptResourceHelper.VehicleScriptResourceIndex index =
                VehicleScriptResourceHelper.parseMtr4VehicleResources(rootObject);

        assertEquals("script_family", index.vehicleScriptIds().get("train_family"));
        assertEquals("script_family", index.vehicleScriptIds().get("train_family_cab_1"));
        assertEquals("script_family", index.vehicleScriptIds().get("train_family_cab_2"));
        assertEquals("script_family", index.vehicleScriptIds().get("train_family_cab_3"));
        assertEquals("script_family", index.vehicleScriptIds().get("train_family_trailer"));
    }

    @Test
    void ignoresVehicleScriptsWithoutReferencesOrForceLoad() {
        JsonObject rootObject = JsonParser.parseString("""
                {
                  "vehicles": [
                    { "id": "train_a", "scriptId": "script_a" }
                  ],
                  "vehicleScripts": [
                    { "id": "script_a" },
                    { "id": "script_b" }
                  ]
                }
                """).getAsJsonObject();

        VehicleScriptResourceHelper.VehicleScriptResourceIndex index =
                VehicleScriptResourceHelper.parseMtr4VehicleResources(rootObject);

        assertTrue(index.shouldParseScript("script_a"));
        assertFalse(index.shouldParseScript("script_b"));
        assertTrue(index.shouldPrefetchData("script_a"));
        assertTrue(index.shouldPrefetchData("script_b"));
    }

    @Test
    void respectsExplicitSkipDataPrefetchingFlag() {
        JsonObject rootObject = JsonParser.parseString("""
                {
                  "vehicles": [
                    { "id": "train_a", "scriptId": "script_a" }
                  ],
                  "vehicleScripts": [
                    { "id": "script_a", "skipDataPrefetching": true },
                    { "id": "script_b", "forceLoad": true, "skipDataPrefetching": true }
                  ]
                }
                """).getAsJsonObject();

        VehicleScriptResourceHelper.VehicleScriptResourceIndex index =
                VehicleScriptResourceHelper.parseMtr4VehicleResources(rootObject);

        assertFalse(index.shouldPrefetchData("script_a"));
        assertFalse(index.shouldPrefetchData("script_b"));
    }

    @Test
    void parsesLegacyCustomTrainScriptOverridesAndHiddenDisplayFlags() {
        JsonObject rootObject = JsonParser.parseString("""
                {
                  "custom_trains": {
                    "train_a": {
                      "script_id": "legacy_override",
                      "hide_display_cube": true
                    },
                    "train_b": {
                      "script_files": ["mtr:vehicles/train_b.js"]
                    }
                  }
                }
                """).getAsJsonObject();

        VehicleScriptResourceHelper.VehicleScriptResourceIndex index =
                VehicleScriptResourceHelper.parseMtr4VehicleResources(rootObject);

        assertEquals("legacy_override", index.vehicleScriptIds().get("mtr_custom_train_train_a"));
        assertEquals("legacy_override", index.vehicleScriptIds().get("mtr_custom_train_train_a_cab_1"));
        assertEquals("mtr_custom_train_train_b", index.vehicleScriptIds().get("mtr_custom_train_train_b"));
        assertEquals("mtr_custom_train_train_b", index.vehicleScriptIds().get("mtr_custom_train_train_b_trailer"));
        assertTrue(index.vehiclesWithHiddenDisplayParts().contains("mtr_custom_train_train_a"));
        assertTrue(index.vehiclesWithHiddenDisplayParts().contains("mtr_custom_train_train_a_cab_2"));
        assertFalse(index.vehiclesWithHiddenDisplayParts().contains("mtr_custom_train_train_b"));
        assertTrue(index.shouldParseScript("legacy_override"));
        assertTrue(index.shouldParseScript("mtr_custom_train_train_b"));
        assertTrue(index.shouldPrefetchData("legacy_override"));
        assertTrue(index.shouldPrefetchData("mtr_custom_train_train_b"));
    }
}
