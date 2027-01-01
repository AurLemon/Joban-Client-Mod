package com.lx862.jcm.mod.client.screen;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

class PidsPresetMetadataParserTest {

    private static final String RESOURCE_PATH = "/assets/jsblock/joban_custom_resources.json";
    private static final String PIDS_1A_SCRIPT_PATH = "/assets/jsblock/scripts/builtin/pids_1a.js";

    @Test
    void marksOnlyPids1aAsSupportedScriptPresetInMvp() throws Exception {
        List<PidsPresetMetadata> presets = PidsPresetMetadataParser.parse(readResource(RESOURCE_PATH));
        PidsPresetMetadata pids1a = findById(presets, "pids_1a");
        PidsPresetMetadata rvPids = findById(presets, "rv_pids");
        PidsPresetMetadata lcdPids = findById(presets, "lcd_pids");

        assertNotNull(pids1a);
        assertNotNull(rvPids);
        assertNotNull(lcdPids);

        assertTrue(pids1a.scripted());
        assertTrue(pids1a.usesNativeMvpRenderer());
        assertTrue(pids1a.isSupportedInMvp());

        assertFalse(rvPids.scripted());
        assertTrue(rvPids.isSupportedInMvp());

        assertFalse(lcdPids.scripted());
        assertTrue(lcdPids.isSupportedInMvp());
    }

    @Test
    void filtersAllowedAndSupportedPresetsByPidsType() throws Exception {
        List<PidsPresetMetadata> presets = PidsPresetMetadataParser.parse(readResource(RESOURCE_PATH));
        List<PidsPresetMetadata> pids1aAllowed = presets.stream().filter(preset -> preset.isAllowedFor("pids_1a")).toList();
        List<PidsPresetMetadata> pids4Allowed = presets.stream().filter(preset -> preset.isAllowedFor("pids_4")).toList();
        List<PidsPresetMetadata> pids4Supported = pids4Allowed.stream().filter(PidsPresetMetadata::isSupportedInMvp).toList();

        assertEquals(List.of("pids_1a"), pids1aAllowed.stream().map(PidsPresetMetadata::id).toList());
        assertEquals(List.of("rv_pids", "door_cls_psd", "door_cls_apg", "door_cls_train", "lcd_pids", "pids_1a"),
                pids4Allowed.stream().map(PidsPresetMetadata::id).toList());
        assertEquals(pids4Allowed.stream().map(PidsPresetMetadata::id).toList(),
                pids4Supported.stream().map(PidsPresetMetadata::id).toList());
    }

    @Test
    void describesSupportStatusConsistently() throws Exception {
        List<PidsPresetMetadata> presets = PidsPresetMetadataParser.parse(readResource(RESOURCE_PATH));
        PidsPresetMetadata pids1a = findById(presets, "pids_1a");
        PidsPresetMetadata rvPids = findById(presets, "rv_pids");

        assertEquals("Script preset, native compatibility renderer active", pids1a.supportStatusText());
        assertEquals("Built-in static preset", rvPids.supportStatusText());
        assertEquals("PIDS 1A [script]", pids1a.displayName());
        assertEquals("Hong Kong Railway Vision PIDS", rvPids.displayName());
    }

    @Test
    void laterBuiltinEntriesOverrideEarlierDefinitionsAndKeepOtherPresets() {
        List<PidsPresetMetadata> presets = PidsPresetMetadataParser.parseAll(List.of(
                """
                {
                  "pids_images": [
                    {
                      "id": "rv_pids",
                      "name": "Base RV",
                      "background": "jsblock:textures/base.png",
                      "color": "000000"
                    },
                    {
                      "id": "base_only",
                      "name": "Base Only",
                      "background": "jsblock:textures/base.png"
                    }
                  ]
                }
                """,
                """
                {
                  "pids_images": [
                    {
                      "id": "rv_pids",
                      "name": "Override RV",
                      "builtin": true,
                      "background": "jsblock:textures/override.png",
                      "color": "FFFFFF",
                      "showClock": true
                    },
                    {
                      "id": "override_only",
                      "name": "Override Only",
                      "background": "jsblock:textures/override.png"
                    }
                  ]
                }
                """));

        assertEquals(List.of("rv_pids", "base_only", "override_only"), presets.stream().map(PidsPresetMetadata::id).toList());
        assertEquals("Override RV", findById(presets, "rv_pids").name());
        assertEquals("jsblock:textures/override.png", findById(presets, "rv_pids").background());
        assertTrue(findById(presets, "rv_pids").showClock());
    }

    @Test
    void marksPresetAsNativeWhenItUsesSupportedBuiltinScriptFile() {
        List<PidsPresetMetadata> presets = PidsPresetMetadataParser.parseAll(List.of(
                """
                {
                  "pids_images": [
                    {
                      "id": "custom_native_alias",
                      "name": "Custom Native Alias",
                      "scriptFiles": ["jsblock:scripts/builtin/pids_1a.js"]
                    },
                    {
                      "id": "custom_unsupported_script",
                      "name": "Custom NonNative Script",
                      "scriptFiles": ["example:custom/script.js"]
                    }
                  ]
                }
                """));

        PidsPresetMetadata customNativeAlias = findById(presets, "custom_native_alias");
        PidsPresetMetadata customExternalScript = findById(presets, "custom_unsupported_script");

        assertNotNull(customNativeAlias);
        assertNotNull(customExternalScript);
        assertTrue(customNativeAlias.usesNativeMvpRenderer());
        assertTrue(customNativeAlias.isSupportedInMvp());
        assertFalse(customExternalScript.usesNativeMvpRenderer());
        assertTrue(customExternalScript.isSupportedInMvp());
    }

    @Test
    void marksPresetAsNativeWhenItUsesMtr4ScriptLocationsKey() {
        List<PidsPresetMetadata> presets = PidsPresetMetadataParser.parseAll(List.of(
                """
                {
                  "pids_images": [
                    {
                      "id": "custom_mtr4_script_location_native",
                      "name": "Custom MTR4 Script Location Native",
                      "scriptLocations": ["jsblock:scripts/builtin/pids_1a.js"]
                    },
                    {
                      "id": "custom_mtr4_script_location_unsupported",
                      "name": "Custom MTR4 Script Location NonNative",
                      "scriptLocations": ["example:custom/script.js"]
                    }
                  ]
                }
                """));

        PidsPresetMetadata customMtr4ScriptLocationNative = findById(presets, "custom_mtr4_script_location_native");
        PidsPresetMetadata customMtr4ScriptLocationNonNative = findById(presets, "custom_mtr4_script_location_unsupported");

        assertNotNull(customMtr4ScriptLocationNative);
        assertNotNull(customMtr4ScriptLocationNonNative);
        assertTrue(customMtr4ScriptLocationNative.scripted());
        assertTrue(customMtr4ScriptLocationNative.usesNativeMvpRenderer());
        assertTrue(customMtr4ScriptLocationNative.isSupportedInMvp());
        assertTrue(customMtr4ScriptLocationNonNative.scripted());
        assertFalse(customMtr4ScriptLocationNonNative.usesNativeMvpRenderer());
        assertTrue(customMtr4ScriptLocationNonNative.isSupportedInMvp());
    }

    @Test
    void marksPresetAsNativeWhenItEmbedsBuiltinPids1aScriptText() throws Exception {
        String pids1aScript = readResource(PIDS_1A_SCRIPT_PATH);
        List<PidsPresetMetadata> presets = PidsPresetMetadataParser.parseAll(List.of(
                """
                {
                  "pids_images": [
                    {
                      "id": "custom_inline_native",
                      "name": "Custom Inline Native",
                      "scriptTexts": [%s]
                    },
                    {
                      "id": "custom_inline_unsupported",
                      "name": "Custom Inline NonNative",
                      "scriptTexts": ["function render(){return 'nope';}"]
                    }
                  ]
                }
                """.formatted(toJsonStringLiteral(pids1aScript))));

        PidsPresetMetadata customInlineNative = findById(presets, "custom_inline_native");
        PidsPresetMetadata customInlineNonNative = findById(presets, "custom_inline_unsupported");

        assertNotNull(customInlineNative);
        assertNotNull(customInlineNonNative);
        assertTrue(customInlineNative.usesNativeMvpRenderer());
        assertTrue(customInlineNative.isSupportedInMvp());
        assertFalse(customInlineNonNative.usesNativeMvpRenderer());
        assertTrue(customInlineNonNative.isSupportedInMvp());
    }

    @Test
    void marksPresetAsNativeWhenItUsesMtr4PrependExpressionsKey() throws Exception {
        String pids1aScript = readResource(PIDS_1A_SCRIPT_PATH);
        List<PidsPresetMetadata> presets = PidsPresetMetadataParser.parseAll(List.of(
                """
                {
                  "pids_images": [
                    {
                      "id": "custom_mtr4_native",
                      "name": "Custom MTR4 Native",
                      "prependExpressions": [%s]
                    },
                    {
                      "id": "custom_mtr4_unsupported",
                      "name": "Custom MTR4 NonNative",
                      "prependExpressions": ["function render(){return 'nope';}"]
                    }
                  ]
                }
                """.formatted(toJsonStringLiteral(pids1aScript))));

        PidsPresetMetadata customMtr4Native = findById(presets, "custom_mtr4_native");
        PidsPresetMetadata customMtr4NonNative = findById(presets, "custom_mtr4_unsupported");

        assertNotNull(customMtr4Native);
        assertNotNull(customMtr4NonNative);
        assertTrue(customMtr4Native.scripted());
        assertTrue(customMtr4Native.usesNativeMvpRenderer());
        assertTrue(customMtr4Native.isSupportedInMvp());
        assertTrue(customMtr4NonNative.scripted());
        assertFalse(customMtr4NonNative.usesNativeMvpRenderer());
        assertTrue(customMtr4NonNative.isSupportedInMvp());
    }

    private static PidsPresetMetadata findById(List<PidsPresetMetadata> presets, String id) {
        return presets.stream().filter(preset -> preset.id().equals(id)).findFirst().orElse(null);
    }

    private static String readResource(String resourcePath) throws IOException {
        try (InputStream inputStream = PidsPresetMetadataParserTest.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IOException("Missing test resource: " + resourcePath);
            }
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static String toJsonStringLiteral(String value) {
        return "\"" + value
                .replace("\\", "\\\\")
                .replace("\"", "\\\"")
                .replace("\r", "\\r")
                .replace("\n", "\\n") + "\"";
    }
}
