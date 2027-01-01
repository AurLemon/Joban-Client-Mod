package com.lx862.jcm.mod.config;

import com.google.gson.JsonParser;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import net.neoforged.fml.loading.FMLPaths;

public final class JCMClientConfig {
    private static final Path CONFIG_DIR = FMLPaths.CONFIGDIR.get().resolve("jsblock");
    private static final Path CONFIG_PATH = CONFIG_DIR.resolve("client.toml");

    public static final JCMClientConfig INSTANCE = load();

    public final TrackedValue<Boolean> disableRendering = new TrackedValue<>(false);
    public final TrackedValue<Boolean> debugMode = new TrackedValue<>(false);
    public final Scripting scripting = new Scripting();
    public final MTRPatch mtrPatch = new MTRPatch();

    private JCMClientConfig() {
    }

    public static void init() {
        // Trigger static initialization.
    }

    public static final class Scripting {
        public final TrackedValue<Boolean> skipScriptParsing = new TrackedValue<>(false);
        public final TrackedValue<Boolean> scriptDebugMode = new TrackedValue<>(false);
        public final TrackedValue<Boolean> disableScriptRestrictions = new TrackedValue<>(false);
        public final TrackedValue<Boolean> showLogSource = new TrackedValue<>(false);
    }

    public static final class MTRPatch {
        public final TrackedValue<Boolean> disableRailRendering = new TrackedValue<>(false);
        public final TrackedValue<Boolean> hideRidingVehicle = new TrackedValue<>(false);
        public final TrackedValue<Boolean> showDashboardTooltip = new TrackedValue<>(true);
        public final TrackedValue<Boolean> legacyNteForgeAxes = new TrackedValue<>(false);
        public final TrackedValue<Boolean> railCullingImprovement = new TrackedValue<>(false);
    }

    public static final class TrackedValue<T> {
        private T value;

        public TrackedValue(T value) {
            this.value = value;
        }

        public T value() {
            return value;
        }

        public void setValue(T value) {
            this.value = value;
        }
    }

    private static JCMClientConfig load() {
        JCMClientConfig config = new JCMClientConfig();
        if (Files.exists(CONFIG_PATH)) {
            try {
                applyToml(config, Files.readAllLines(CONFIG_PATH, StandardCharsets.UTF_8));
            } catch (IOException exception) {
                throw new UncheckedIOException("Failed to read JCM client config: " + CONFIG_PATH, exception);
            }
        } else {
            importLegacySettings(config, CONFIG_DIR.resolveSibling("jsblock_client.json"));
        }
        writeDefaultsIfMissing(config);
        return config;
    }

    private static void importLegacySettings(JCMClientConfig config, Path path) {
        if (!Files.isRegularFile(path)) return;
        try (var reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
            var legacy = JsonParser.parseReader(reader).getAsJsonObject();
            var rendering = legacy.get("disable_rendering");
            if (rendering != null && rendering.isJsonPrimitive() && rendering.getAsJsonPrimitive().isBoolean()) {
                config.disableRendering.setValue(rendering.getAsBoolean());
            }
            var debug = legacy.get("debug_mode");
            if (debug != null && debug.isJsonPrimitive() && debug.getAsJsonPrimitive().isBoolean()) {
                config.debugMode.setValue(debug.getAsBoolean());
                config.scripting.scriptDebugMode.setValue(debug.getAsBoolean());
            }
            // Never carry a legacy request to disable script restrictions into a new installation.
        } catch (IOException | com.google.gson.JsonParseException | IllegalStateException error) {
            org.slf4j.LoggerFactory.getLogger(JCMClientConfig.class).warn("Cannot read legacy JCM client settings", error);
        }
    }

    private static void applyToml(JCMClientConfig config, List<String> lines) {
        String section = "";
        for (String rawLine : lines) {
            String line = stripComment(rawLine).trim();
            if (line.isEmpty()) {
                continue;
            }
            if (line.startsWith("[") && line.endsWith("]")) {
                section = line.substring(1, line.length() - 1).trim();
                continue;
            }
            int separatorIndex = line.indexOf('=');
            if (separatorIndex < 0) {
                continue;
            }
            String key = line.substring(0, separatorIndex).trim();
            String value = line.substring(separatorIndex + 1).trim();
            applyBoolean(config, section, key, parseBoolean(value));
        }
    }

    private static String stripComment(String line) {
        int commentIndex = line.indexOf('#');
        return commentIndex >= 0 ? line.substring(0, commentIndex) : line;
    }

    private static boolean parseBoolean(String rawValue) {
        String normalized = rawValue.trim();
        if ((normalized.startsWith("\"") && normalized.endsWith("\"")) || (normalized.startsWith("'") && normalized.endsWith("'"))) {
            normalized = normalized.substring(1, normalized.length() - 1);
        }
        return "true".equalsIgnoreCase(normalized);
    }

    private static void applyBoolean(JCMClientConfig config, String section, String key, boolean value) {
        switch (section) {
            case "":
                if ("disableRendering".equals(key)) {
                    config.disableRendering.setValue(value);
                } else if ("debugMode".equals(key)) {
                    config.debugMode.setValue(value);
                }
                break;
            case "scripting":
                if ("skipScriptParsing".equals(key)) {
                    config.scripting.skipScriptParsing.setValue(value);
                } else if ("scriptDebugMode".equals(key)) {
                    config.scripting.scriptDebugMode.setValue(value);
                } else if ("disableScriptRestrictions".equals(key)) {
                    config.scripting.disableScriptRestrictions.setValue(value);
                } else if ("showLogSource".equals(key)) {
                    config.scripting.showLogSource.setValue(value);
                }
                break;
            case "mtrPatch":
                if ("disableRailRendering".equals(key)) {
                    config.mtrPatch.disableRailRendering.setValue(value);
                } else if ("hideRidingVehicle".equals(key)) {
                    config.mtrPatch.hideRidingVehicle.setValue(value);
                } else if ("showDashboardTooltip".equals(key)) {
                    config.mtrPatch.showDashboardTooltip.setValue(value);
                } else if ("legacyNteForgeAxes".equals(key)) {
                    config.mtrPatch.legacyNteForgeAxes.setValue(value);
                } else if ("railCullingImprovement".equals(key)) {
                    config.mtrPatch.railCullingImprovement.setValue(value);
                }
                break;
            default:
                break;
        }
    }

    public void saveChanges(java.util.Map<TrackedValue<Boolean>, Boolean> changes) throws IOException {
        List<String> lines = Files.readAllLines(CONFIG_PATH, StandardCharsets.UTF_8);
        // Update only edited keys, preserving comments, unknown settings and other sections.
        for (var entry : changes.entrySet()) {
            String path = pathOf(entry.getKey());
            int dot = path.indexOf('.');
            String section = dot < 0 ? "" : path.substring(0, dot);
            String key = path.substring(dot + 1);
            int start = 0;
            if (!section.isEmpty()) {
                while (start < lines.size() && !stripComment(lines.get(start)).trim().equals("[" + section + "]")) start++;
                if (start == lines.size()) lines.add("[" + section + "]");
                start++;
            }
            boolean found = false;
            int index = start;
            for (; index < lines.size(); index++) {
                String line = lines.get(index);
                String content = stripComment(line).trim();
                if (content.startsWith("[")) break;
                int equals = content.indexOf('=');
                if (equals > 0 && content.substring(0, equals).trim().equals(key)) {
                    int comment = line.indexOf('#');
                    lines.set(index, key + " = " + entry.getValue() + (comment < 0 ? "" : " " + line.substring(comment)));
                    found = true;
                }
            }
            if (!found) lines.add(index, key + " = " + entry.getValue());
        }
        if (changes.isEmpty()) return;
        Path temp = Files.createTempFile(CONFIG_DIR, "client-", ".toml");
        try {
            Files.write(temp, lines, StandardCharsets.UTF_8);
            Files.move(temp, CONFIG_PATH, java.nio.file.StandardCopyOption.ATOMIC_MOVE, java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            changes.forEach(TrackedValue::setValue);
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    private String pathOf(TrackedValue<Boolean> setting) {
        if (setting == disableRendering) return "disableRendering";
        if (setting == mtrPatch.showDashboardTooltip) return "mtrPatch.showDashboardTooltip";
        if (setting == mtrPatch.disableRailRendering) return "mtrPatch.disableRailRendering";
        if (setting == debugMode) return "debugMode";
        if (setting == scripting.skipScriptParsing) return "scripting.skipScriptParsing";
        if (setting == scripting.scriptDebugMode) return "scripting.scriptDebugMode";
        if (setting == scripting.showLogSource) return "scripting.showLogSource";
        if (setting == mtrPatch.hideRidingVehicle) return "mtrPatch.hideRidingVehicle";
        throw new IllegalArgumentException("Unknown client setting");
    }

    private static void writeDefaultsIfMissing(JCMClientConfig config) {
        try {
            Files.createDirectories(CONFIG_DIR);
            if (Files.exists(CONFIG_PATH)) {
                return;
            }
            Files.write(CONFIG_PATH, serialize(config), StandardCharsets.UTF_8);
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to write JCM client config: " + CONFIG_PATH, exception);
        }
    }

    private static List<String> serialize(JCMClientConfig config) {
        List<String> lines = new ArrayList<>();
        lines.add("disableRendering = " + config.disableRendering.value());
        lines.add("debugMode = " + config.debugMode.value());
        lines.add("");
        lines.add("[scripting]");
        lines.add("skipScriptParsing = " + config.scripting.skipScriptParsing.value());
        lines.add("scriptDebugMode = " + config.scripting.scriptDebugMode.value());
        lines.add("disableScriptRestrictions = " + config.scripting.disableScriptRestrictions.value());
        lines.add("showLogSource = " + config.scripting.showLogSource.value());
        lines.add("");
        lines.add("[mtrPatch]");
        lines.add("disableRailRendering = " + config.mtrPatch.disableRailRendering.value());
        lines.add("hideRidingVehicle = " + config.mtrPatch.hideRidingVehicle.value());
        lines.add("showDashboardTooltip = " + config.mtrPatch.showDashboardTooltip.value());
        lines.add("# Legacy NTE arrays only. Set true for the Forge 2.2 sign convention on the X axis.");
        lines.add("legacyNteForgeAxes = " + config.mtrPatch.legacyNteForgeAxes.value());
        lines.add("railCullingImprovement = " + config.mtrPatch.railCullingImprovement.value());
        return lines;
    }
}
