package com.lx862.jcm.mod.client.debug;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public final class JcmDebugLog {
    private static final Map<String, Long> LAST_LOG_TIMES = new ConcurrentHashMap<>();

    private JcmDebugLog() {
    }

    public static void resetRateLimit() {
        LAST_LOG_TIMES.clear();
    }

    public static void log(String category, String message) {
        // JCM debug file logging is intentionally disabled.
    }

    public static boolean shouldLog(String key, long minIntervalMillis) {
        long now = System.currentTimeMillis();
        Long previous = LAST_LOG_TIMES.put(key, now);
        return previous == null || now - previous >= minIntervalMillis;
    }
}
