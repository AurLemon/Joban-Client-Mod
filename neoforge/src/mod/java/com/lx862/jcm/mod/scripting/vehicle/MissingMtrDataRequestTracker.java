package com.lx862.jcm.mod.scripting.vehicle;

import com.lx862.jcm.mod.networking.payload.MissingMtrDataRequestPlanner;
import com.lx862.jcm.mod.scripting.MTRDatasetHolder;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

final class MissingMtrDataRequestTracker {
    static final long PENDING_RETRY_TICKS = 40;

    private final Map<Long, Long> stationRequests = new HashMap<>();
    private final Map<Long, Long> sidingRequests = new HashMap<>();
    private final Map<Long, Long> routeRequests = new HashMap<>();
    private final Map<Long, Long> platformRequests = new HashMap<>();

    MissingMtrDataRequestPlanner.MissingIds filterMissing(
            MissingMtrDataRequestPlanner.MissingIds missingIds,
            MTRDatasetHolder cache,
            long currentTick) {
        return new MissingMtrDataRequestPlanner.MissingIds(
                filterIds(missingIds.stationIds(), stationRequests, cache.stationIdMap, currentTick),
                filterIds(missingIds.sidingIds(), sidingRequests, cache.sidingIdMap, currentTick),
                filterIds(missingIds.routeIds(), routeRequests, cache.routeIdMap, currentTick),
                filterIds(missingIds.platformIds(), platformRequests, cache.platformIdMap, currentTick));
    }

    void markRequested(MissingMtrDataRequestPlanner.MissingIds missingIds, long currentTick) {
        markRequested(stationRequests, missingIds.stationIds(), currentTick);
        markRequested(sidingRequests, missingIds.sidingIds(), currentTick);
        markRequested(routeRequests, missingIds.routeIds(), currentTick);
        markRequested(platformRequests, missingIds.platformIds(), currentTick);
    }

    void acknowledge(MTRDatasetHolder data) {
        data.stationIdMap.keySet().forEach(stationRequests::remove);
        data.sidingIdMap.keySet().forEach(sidingRequests::remove);
        data.routeIdMap.keySet().forEach(routeRequests::remove);
        data.platformIdMap.keySet().forEach(platformRequests::remove);
    }

    void clearAll() {
        stationRequests.clear();
        sidingRequests.clear();
        routeRequests.clear();
        platformRequests.clear();
    }

    private static long[] filterIds(long[] ids, Map<Long, Long> pendingRequests, Map<Long, ?> cachedIds, long currentTick) {
        List<Long> filteredIds = new ArrayList<>();
        for (long id : ids) {
            if (id <= 0 || cachedIds.containsKey(id)) {
                continue;
            }

            Long requestedAtTick = pendingRequests.get(id);
            if (requestedAtTick == null || currentTick - requestedAtTick >= PENDING_RETRY_TICKS) {
                filteredIds.add(id);
            }
        }
        return toLongArray(filteredIds);
    }

    private static void markRequested(Map<Long, Long> pendingRequests, long[] ids, long currentTick) {
        for (long id : ids) {
            if (id > 0) {
                pendingRequests.put(id, currentTick);
            }
        }
    }

    private static long[] toLongArray(List<Long> values) {
        long[] array = new long[values.size()];
        for (int i = 0; i < values.size(); i++) {
            array[i] = values.get(i);
        }
        return array;
    }
}
