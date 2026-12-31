package com.lx862.jcm.mod.util;

import com.lx862.jcm.mod.client.screen.PidsPresetMetadata;
import com.lx862.jcm.mod.client.screen.PidsPresetMetadataParser;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.jetbrains.annotations.Nullable;

public final class PidsPresetResolver {
    private static final String FALLBACK_RESOURCE_PATH = "/assets/jsblock/joban_custom_resources.json";
    private static final String RESOURCE_ID = "jsblock:joban_custom_resources.json";
    private static final Map<String, PidsPresetMetadata> FALLBACK_PRESETS_BY_ID = loadFallbackPresets();

    private PidsPresetResolver() {
    }

    // Client resource packs are not part of the server data pack stack. Store the ID only.
    public static String forStorage(String type, String requested, String fallback, ResourceManager resources) {
        String id = normalizeBlank(requested);
        if (id.isBlank() || id.length() > 128 || id.chars().anyMatch(Character::isISOControl)) return fallback;
        var known = loadPresets(resources).get(id);
        return known == null || known.isAllowedFor(type) ? id : fallback;
    }

    public static String resolvePresetId(String pidsType, String requestedPresetId, String defaultPresetId) {
        return resolvePresetId(pidsType, requestedPresetId, defaultPresetId, null);
    }

    public static String resolvePresetId(
            String pidsType,
            String requestedPresetId,
            String defaultPresetId,
            @Nullable ResourceManager resourceManager) {
        return resolvePresetIdFromPresets(pidsType, requestedPresetId, defaultPresetId, loadPresets(resourceManager));
    }

    static String resolvePresetIdFromJsonEntries(
            String pidsType,
            String requestedPresetId,
            String defaultPresetId,
            Iterable<String> jsonEntries) {
        return resolvePresetIdFromPresets(
                pidsType,
                requestedPresetId,
                defaultPresetId,
                indexPresets(PidsPresetMetadataParser.parseAll(jsonEntries)));
    }

    private static String resolvePresetIdFromPresets(
            String pidsType,
            String requestedPresetId,
            String defaultPresetId,
            Map<String, PidsPresetMetadata> presetsById) {
        String fallbackPresetId = normalizeBlank(defaultPresetId);
        String normalizedRequestedPresetId = normalizeBlank(requestedPresetId);
        if (normalizedRequestedPresetId.isEmpty()) {
            return fallbackPresetId;
        }

        PidsPresetMetadata preset = presetsById.get(normalizedRequestedPresetId);
        if (preset == null) {
            return fallbackPresetId;
        }

        if (!preset.isAllowedFor(pidsType) || !preset.isSupportedInMvp()) {
            return fallbackPresetId;
        }

        return preset.id();
    }

    public static boolean isKnownSupportedPreset(String pidsType, String presetId) {
        return isKnownSupportedPreset(pidsType, presetId, null);
    }

    public static boolean isKnownSupportedPreset(String pidsType, String presetId, @Nullable ResourceManager resourceManager) {
        String normalizedPresetId = normalizeBlank(presetId);
        if (normalizedPresetId.isEmpty()) {
            return true;
        }

        return isKnownSupportedPresetFromPresets(pidsType, normalizedPresetId, loadPresets(resourceManager));
    }

    static boolean isKnownSupportedPresetFromJsonEntries(String pidsType, String presetId, Iterable<String> jsonEntries) {
        String normalizedPresetId = normalizeBlank(presetId);
        if (normalizedPresetId.isEmpty()) {
            return true;
        }

        return isKnownSupportedPresetFromPresets(
                pidsType,
                normalizedPresetId,
                indexPresets(PidsPresetMetadataParser.parseAll(jsonEntries)));
    }

    private static boolean isKnownSupportedPresetFromPresets(
            String pidsType,
            String normalizedPresetId,
            Map<String, PidsPresetMetadata> presetsById) {
        PidsPresetMetadata preset = presetsById.get(normalizedPresetId);
        return preset != null && preset.isAllowedFor(pidsType) && preset.isSupportedInMvp();
    }

    public static String getDefaultPresetIdForType(String pidsType) {
        return switch (normalizeBlank(pidsType)) {
            case "pids_1a" -> "pids_1a";
            case "lcd_pids" -> "lcd_pids";
            case "rv_pids", "rv_pids_sil_1", "rv_pids_sil_2", "pids_projector" -> "rv_pids";
            default -> "";
        };
    }

    private static Map<String, PidsPresetMetadata> loadPresets(@Nullable ResourceManager resourceManager) {
        if (resourceManager == null) {
            return FALLBACK_PRESETS_BY_ID;
        }

        try {
            List<String> jsonEntries = readResourceStack(resourceManager);
            if (jsonEntries.isEmpty()) {
                return FALLBACK_PRESETS_BY_ID;
            }
            return indexPresets(PidsPresetMetadataParser.parseAll(jsonEntries));
        } catch (IOException exception) {
            return FALLBACK_PRESETS_BY_ID;
        }
    }

    private static List<String> readResourceStack(ResourceManager resourceManager) throws IOException {
        List<String> jsonEntries = new ArrayList<>();
        ResourceLocation resourceId = ResourceLocation.parse(RESOURCE_ID);
        for (Resource resource : resourceManager.getResourceStack(resourceId)) {
            try (InputStream inputStream = resource.open()) {
                jsonEntries.add(new String(inputStream.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException error) {
                org.slf4j.LoggerFactory.getLogger(PidsPresetResolver.class).warn("Cannot read PIDS presets from {}", resource.sourcePackId(), error);
            }
        }
        return jsonEntries;
    }

    private static Map<String, PidsPresetMetadata> loadFallbackPresets() {
        try (InputStream inputStream = PidsPresetResolver.class.getResourceAsStream(FALLBACK_RESOURCE_PATH)) {
            if (inputStream == null) {
                throw new IllegalStateException("Missing preset resource: " + FALLBACK_RESOURCE_PATH);
            }

            return indexPresets(PidsPresetMetadataParser.parse(new String(inputStream.readAllBytes(), StandardCharsets.UTF_8)));
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load preset resource: " + FALLBACK_RESOURCE_PATH, exception);
        }
    }

    private static Map<String, PidsPresetMetadata> indexPresets(Iterable<PidsPresetMetadata> presets) {
        Map<String, PidsPresetMetadata> presetsById = new LinkedHashMap<>();
        for (PidsPresetMetadata preset : presets) {
            presetsById.put(preset.id(), preset);
        }
        return presetsById;
    }

    private static String normalizeBlank(String value) {
        return value == null ? "" : value.trim();
    }
}
