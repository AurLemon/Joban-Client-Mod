package com.lx862.jcm.mod.config;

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
        }
        writeDefaultsIfMissing(config);
        return config;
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
                } else if ("railCullingImprovement".equals(key)) {
                    config.mtrPatch.railCullingImprovement.setValue(value);
                }
                break;
            default:
                break;
        }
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
        lines.add("railCullingImprovement = " + config.mtrPatch.railCullingImprovement.value());
        return lines;
    }
}
