package com.lx862.jcm.mod.client.screen;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

public final class PidsPresetCatalog {
    private static final String FALLBACK_RESOURCE_PATH = "/assets/jsblock/joban_custom_resources.json";
    private static final ResourceLocation RESOURCE_ID = ResourceLocation.parse("jsblock:joban_custom_resources.json");
    private static List<PresetDefinition> presets;

    private PidsPresetCatalog() {
    }

    public static List<PresetDefinition> getAllowedPresets(String pidsType) {
        return getPresets().stream().filter(preset -> preset.isAllowedFor(pidsType)).toList();
    }

    public static List<PresetDefinition> getBuiltInPresets(String pidsType) {
        return getAllowedPresets(pidsType).stream().filter(PresetDefinition::builtin).toList();
    }

    public static List<PresetDefinition> getCustomPresets(String pidsType) {
        return getAllowedPresets(pidsType).stream().filter(preset -> !preset.builtin()).toList();
    }

    public static List<PresetDefinition> getSupportedAllowedPresets(String pidsType) {
        return getAllowedPresets(pidsType).stream().filter(PresetDefinition::isSupportedInMvp).toList();
    }

    public static PresetDefinition getPreset(String presetId) {
        return getPresets().stream()
                .filter(preset -> preset.id().equals(presetId))
                .findFirst()
                .orElse(null);
    }

    public static String describePreset(String presetId) {
        PresetDefinition preset = getPreset(presetId);
        return preset == null ? presetId : preset.name();
    }

    public static void invalidate() {
        com.lx862.jcm.mod.scripting.pids.PIDSScripts.clear();
        PidsAnimation.clear();
        presets = null;
    }

    private static List<PresetDefinition> getPresets() {
        if (presets == null) {
            presets = loadPresets();
        }
        return presets;
    }

    private static List<PresetDefinition> loadPresets() {
        try {
            List<String> jsonEntries = readResourceStack();
            if (jsonEntries.isEmpty()) {
                jsonEntries = List.of(readFallbackResource());
            }

            return PidsPresetMetadataParser.parseAll(jsonEntries).stream().map(PidsPresetCatalog::fromMetadata).toList();
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to load preset resource: " + RESOURCE_ID, exception);
        }
    }

    private static List<String> readResourceStack() throws IOException {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft == null || minecraft.getResourceManager() == null) {
            return List.of();
        }

        List<String> jsonEntries = new ArrayList<>();
        for (Resource resource : minecraft.getResourceManager().getResourceStack(RESOURCE_ID)) {
            try (InputStream inputStream = resource.open()) {
                jsonEntries.add(new String(inputStream.readAllBytes(), StandardCharsets.UTF_8));
            } catch (IOException exception) {
                org.slf4j.LoggerFactory.getLogger(PidsPresetCatalog.class)
                        .warn("Cannot read PIDS presets from {}", resource.sourcePackId(), exception);
            }
        }
        return jsonEntries;
    }

    private static String readFallbackResource() throws IOException {
        try (InputStream inputStream = PidsPresetCatalog.class.getResourceAsStream(FALLBACK_RESOURCE_PATH)) {
            if (inputStream == null) {
                throw new IllegalStateException("Missing preset resource: " + FALLBACK_RESOURCE_PATH);
            }
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    private static boolean nativeScript(PidsPresetMetadata metadata) {
        if (!metadata.usesNativeMvpRenderer()) return false;
        if (metadata.scriptFiles().isEmpty()) return true;
        var id = ResourceLocation.parse(metadata.scriptFiles().get(0));
        try (var stream = Minecraft.getInstance().getResourceManager().open(id)) {
            return PidsNativeScriptSupport.usesNativeMvpRenderer(List.of(),
                    List.of(new String(stream.readAllBytes(), StandardCharsets.UTF_8)));
        } catch (IOException exception) {
            return false;
        }
    }

    private static PresetDefinition fromMetadata(PidsPresetMetadata metadata) {
        return new PresetDefinition(
                metadata.id(),
                metadata.name(),
                metadata.blacklist(),
                metadata.showClock(),
                metadata.showWeather(),
                metadata.topPadding(),
                metadata.hidePlatform(),
                metadata.scripted(),
                nativeScript(metadata),
                metadata.scriptFiles(),
                metadata.scriptTexts(),
                TextOverflowMode.valueOf(metadata.textOverflowMode()),
                ResourceLocation.parse(metadata.font()),
                metadata.textColor(),
                metadata.background() == null ? null : ResourceLocation.parse(metadata.background()),
                metadata.thumbnail() == null ? null : ResourceLocation.parse(metadata.thumbnail()),
                metadata.hiddenRows(),
                metadata.builtin());
    }

    public record PresetDefinition(
            String id,
            String name,
            List<String> blacklist,
            boolean showClock,
            boolean showWeather,
            boolean topPadding,
            boolean hidePlatform,
            boolean scripted,
            boolean nativeScript,
            List<String> scriptFiles,
            List<String> scriptTexts,
            TextOverflowMode textOverflowMode,
            ResourceLocation font,
            int textColor,
            ResourceLocation background,
            ResourceLocation thumbnail,
            boolean[] hiddenRows,
            boolean builtin) {
        public PresetDefinition {
            blacklist = List.copyOf(blacklist);
            scriptFiles = List.copyOf(scriptFiles);
            scriptTexts = List.copyOf(scriptTexts);
            hiddenRows = hiddenRows.clone();
        }

        public boolean isAllowedFor(String pidsType) {
            return !blacklist.contains(pidsType);
        }

        public String displayName() {
            if (!scripted) {
                return name;
            }
            return name + " [script]";
        }

        public boolean usesNativeMvpRenderer() {
            return nativeScript;
        }

        public boolean isSupportedInMvp() {
            return !scripted || nativeScript || (!com.lx862.jcm.mod.config.JCMClientConfig.INSTANCE.scripting.skipScriptParsing.value()
                    && (!scriptFiles.isEmpty() || !scriptTexts.isEmpty()));
        }

        public String supportStatusText() {
            if (!scripted) {
                return "Built-in static preset";
            }
            return nativeScript ? "Native 1A" : isSupportedInMvp() ? "PIDS script" : "Script disabled";
        }

        public boolean isRowHidden(int rowIndex) {
            return rowIndex >= 0 && rowIndex < hiddenRows.length && hiddenRows[rowIndex];
        }
    }

    public enum TextOverflowMode {
        STRETCH,
        SCALE,
        MARQUEE
    }
}
