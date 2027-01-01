package com.lx862.jcm.mod.client.render;

import net.minecraft.core.BlockPos;
import org.mtr.MTRClient;
import org.mtr.core.operation.ArrivalResponse;
import org.mtr.data.ArrivalsCacheClient;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;

final class ArrivalTimeSupport {
    private ArrivalTimeSupport() {
    }

    // Unlike overhead PIDS, these devices use the closest platform at the device's own height.
    static long dwellSecondsAt(BlockPos pos) {
        LongArrayList platformIds = new LongArrayList(1);
        MTRClient.findClosePlatform(pos, 5, platform -> platformIds.add(platform.getId()));
        if (platformIds.isEmpty()) return -1;

        var arrivals = ArrivalsCacheClient.INSTANCE.requestArrivals(platformIds);
        long offset = ArrivalsCacheClient.INSTANCE.getMillisOffset();
        long now = System.currentTimeMillis();
        for (ArrivalResponse arrival : arrivals) {
            if (hasReached(arrival.getArrival(), offset, now) && !hasReached(arrival.getDeparture(), offset, now)) {
                return secondsUntil(arrival.getDeparture(), offset, now);
            }
        }
        return -1;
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
