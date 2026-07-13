package com.lx862.jcm.mod.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class PidsPresetResolverTest {

    @Test
    void resourceStackPresetCanOverrideFallbackPresetSelection() {
        String resolved = PidsPresetResolver.resolvePresetIdFromJsonEntries(
                "rv_pids",
                "resource_pack_override",
                "rv_pids",
                List.of("""
                        {
                          "pids_images": [
                            {
                              "id": "resource_pack_override",
                              "name": "Resource Pack Override",
                              "builtin": true,
                              "background": "jsblock:textures/block/pids/custom.png",
                              "color": "000000"
                            }
                          ]
                        }
                        """));

        assertEquals("resource_pack_override", resolved);
    }

    @Test
    void resourceStackSupportCheckAllowsOverlayPreset() {
        boolean supported = PidsPresetResolver.isKnownSupportedPresetFromJsonEntries(
                "rv_pids",
                "resource_pack_override",
                List.of("""
                        {
                          "pids_images": [
                            {
                              "id": "resource_pack_override",
                              "name": "Resource Pack Override",
                              "builtin": true,
                              "background": "jsblock:textures/block/pids/custom.png",
                              "color": "000000"
                            }
                          ]
                        }
                        """));

        assertTrue(supported);
    }

    @Test
    void unsupportedScriptPresetFromResourceStackStillFallsBack() {
        String resolved = PidsPresetResolver.resolvePresetIdFromJsonEntries(
                "rv_pids",
                "unsupported_script",
                "rv_pids",
                List.of("""
                        {
                          "pids_images": [
                            {
                              "id": "unsupported_script",
                              "name": "Unsupported Script",
                              "scriptLocations": ["jsblock:scripts/custom/unsupported.js"]
                            }
                          ]
                        }
                        """));

        assertEquals("rv_pids", resolved);
    }

    @Test
    void unsupportedScriptPresetFromResourceStackIsRejected() {
        boolean supported = PidsPresetResolver.isKnownSupportedPresetFromJsonEntries(
                "rv_pids",
                "unsupported_script",
                List.of("""
                        {
                          "pids_images": [
                            {
                              "id": "unsupported_script",
                              "name": "Unsupported Script",
                              "scriptLocations": ["jsblock:scripts/custom/unsupported.js"]
                            }
                          ]
                        }
                        """));

        assertFalse(supported);
    }
}
