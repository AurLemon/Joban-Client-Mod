package com.lx862.jcm.mod.client.debug;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.neoforged.fml.loading.FMLPaths;

public final class JcmDebugLog {
    private static final DateTimeFormatter TIMESTAMP_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss.SSS");
    private static final Path LOG_PATH = FMLPaths.GAMEDIR.get().resolve("logs").resolve("jcm.log");
    private static final Map<String, Long> LAST_LOG_TIMES = new ConcurrentHashMap<>();

    private JcmDebugLog() {
    }

    public static void resetRateLimit() {
        LAST_LOG_TIMES.clear();
    }

    public static void log(String category, String message) {
        writeLine(category, message);
    }

    public static boolean shouldLog(String key, long minIntervalMillis) {
        long now = System.currentTimeMillis();
        Long previous = LAST_LOG_TIMES.put(key, now);
        return previous == null || now - previous >= minIntervalMillis;
    }

    private static synchronized void writeLine(String category, String message) {
        try {
            Files.createDirectories(LOG_PATH.getParent());
            Files.writeString(
                    LOG_PATH,
                    TIMESTAMP_FORMAT.format(LocalDateTime.now()) + " [" + category + "] " + message + System.lineSeparator(),
                    StandardCharsets.UTF_8,
                    StandardOpenOption.CREATE,
                    StandardOpenOption.WRITE,
                    StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }
}
