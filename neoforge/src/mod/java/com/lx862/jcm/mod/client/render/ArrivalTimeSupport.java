package com.lx862.jcm.mod.client.render;

final class ArrivalTimeSupport {
    private ArrivalTimeSupport() {
    }

    static boolean hasReached(long eventMillis, long millisOffset, long nowMillis) {
        return remainingMillis(eventMillis, millisOffset, nowMillis) <= 0L;
    }

    static long remainingMillis(long eventMillis, long millisOffset, long nowMillis) {
        return eventMillis - millisOffset - nowMillis;
    }

    static long secondsUntil(long eventMillis, long millisOffset, long nowMillis) {
        return Math.max(0L, remainingMillis(eventMillis, millisOffset, nowMillis) / 1000L);
    }
}
