package com.lx862.jcm.mod.client.render;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import net.neoforged.fml.loading.FMLPaths;

/** Client-local display adjustments made from the PIDS configuration screen. */
public final class PidsRenderCalibration {
    private static final Path CONFIG_PATH = FMLPaths.CONFIGDIR.get().resolve("jsblock/pids-render-calibration.properties");
    private static final PidsRenderCalibration INSTANCE = load();
    private final Map<String, Calibration> calibrations = new HashMap<>();

    private PidsRenderCalibration() {
    }

    public static Calibration get(String pidsType) {
        if (!PidsRenderCalibrationFeature.isEnabled()) {
            return Calibration.DEFAULT;
        }
        return INSTANCE.calibrations.getOrDefault(pidsType, Calibration.DEFAULT);
    }

    /**
     * The renderer's uncalibrated transform. Calibration values remain deltas
     * so existing local settings keep working when the renderer changes.
     */
    public static Calibration getBaseTransform(String pidsType) {
        return switch (pidsType) {
            case "pids_1a" -> new Calibration(
                    new Transform(0.435F, 0.150F, -0.130F, 0.0F),
                    new Transform(0.405F, 0.140F, 0.130F, 0.0F));
            case "lcd_pids" -> new Calibration(
                    new Transform(0.170F, 0.105F, -0.130F, 0.0F),
                    new Transform(0.165F, 0.100F, 0.130F, 0.0F));
            case "rv_pids" -> new Calibration(
                    new Transform(0.175F, 0.140F, -0.128F, 0.0F),
                    new Transform(0.175F, 0.135F, 0.128F, 0.0F));
            case "rv_pids_sil_1", "rv_pids_sil_2" -> new Calibration(
                    new Transform(0.185F, 0.135F, -0.645F, -22.5F),
                    new Transform(0.175F, 0.150F, 0.655F, 22.5F));
            default -> Calibration.DEFAULT;
        };
    }

    public static Calibration getEffectiveTransform(String pidsType) {
        Calibration base = getBaseTransform(pidsType);
        Calibration delta = get(pidsType);
        return new Calibration(add(base.front(), delta.front()), add(base.back(), delta.back()));
    }

    public static Calibration toCalibrationDelta(String pidsType, Calibration effectiveTransform) {
        Calibration base = getBaseTransform(pidsType);
        return new Calibration(subtract(effectiveTransform.front(), base.front()), subtract(effectiveTransform.back(), base.back()));
    }

    public static void set(String pidsType, Calibration calibration) {
        if (!PidsRenderCalibrationFeature.isEnabled()) {
            return;
        }
        if (calibration.equals(Calibration.DEFAULT)) {
            INSTANCE.calibrations.remove(pidsType);
        } else {
            INSTANCE.calibrations.put(pidsType, calibration);
        }
    }

    public static void save() {
        if (!PidsRenderCalibrationFeature.isEnabled()) {
            return;
        }
        Properties properties = new Properties();
        INSTANCE.calibrations.forEach((pidsType, calibration) -> {
            writeTransform(properties, pidsType + ".front", calibration.front());
            writeTransform(properties, pidsType + ".back", calibration.back());
        });

        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (var output = Files.newOutputStream(CONFIG_PATH)) {
                properties.store(output, "JCM PIDS renderer calibration");
            }
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to save PIDS render calibration", exception);
        }
    }

    private static PidsRenderCalibration load() {
        PidsRenderCalibration calibration = new PidsRenderCalibration();
        if (!PidsRenderCalibrationFeature.isEnabled()) {
            return calibration;
        }
        if (!Files.exists(CONFIG_PATH)) {
            return calibration;
        }

        Properties properties = new Properties();
        try (var input = Files.newInputStream(CONFIG_PATH)) {
            properties.load(input);
        } catch (IOException exception) {
            throw new UncheckedIOException("Failed to read PIDS render calibration", exception);
        }

        for (String key : properties.stringPropertyNames()) {
            if (!key.endsWith(".front.x")) {
                continue;
            }
            String pidsType = key.substring(0, key.length() - ".front.x".length());
            calibration.calibrations.put(pidsType, new Calibration(
                    readTransform(properties, pidsType + ".front"),
                    readTransform(properties, pidsType + ".back")));
        }
        return calibration;
    }

    private static void writeTransform(Properties properties, String prefix, Transform transform) {
        properties.setProperty(prefix + ".x", Float.toString(transform.x()));
        properties.setProperty(prefix + ".y", Float.toString(transform.y()));
        properties.setProperty(prefix + ".z", Float.toString(transform.z()));
        properties.setProperty(prefix + ".tilt", Float.toString(transform.tilt()));
    }

    private static Transform readTransform(Properties properties, String prefix) {
        return new Transform(
                readFloat(properties, prefix + ".x"),
                readFloat(properties, prefix + ".y"),
                readFloat(properties, prefix + ".z"),
                readFloat(properties, prefix + ".tilt"));
    }

    private static float readFloat(Properties properties, String key) {
        try {
            return Float.parseFloat(properties.getProperty(key, "0"));
        } catch (NumberFormatException ignored) {
            return 0.0F;
        }
    }

    private static Transform add(Transform left, Transform right) {
        return new Transform(left.x() + right.x(), left.y() + right.y(), left.z() + right.z(), left.tilt() + right.tilt());
    }

    private static Transform subtract(Transform left, Transform right) {
        return new Transform(left.x() - right.x(), left.y() - right.y(), left.z() - right.z(), left.tilt() - right.tilt());
    }

    public record Transform(float x, float y, float z, float tilt) {
        public static final Transform ZERO = new Transform(0.0F, 0.0F, 0.0F, 0.0F);
    }

    public record Calibration(Transform front, Transform back) {
        public static final Calibration DEFAULT = new Calibration(Transform.ZERO, Transform.ZERO);

        public Transform transform(boolean backFace) {
            return backFace ? back : front;
        }
    }
}
