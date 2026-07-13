package com.lx862.mtrscripting.mod.impl.mtr.vehicle;

import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;
import java.util.HashMap;
import java.util.Map;

final class VehicleStopsRequestTracker {
    private final Map<Long, CacheEntry> cache = new HashMap<>();

    boolean shouldRequest(long vehicleId, long sidingId) {
        CacheEntry cacheEntry = cache.get(vehicleId);
        return cacheEntry == null || cacheEntry.sidingId != sidingId;
    }

    void markPending(long vehicleId, long sidingId) {
        cache.put(vehicleId, new CacheEntry(sidingId, null));
    }

    void put(long vehicleId, long sidingId, SimplifiedStopsData stopsData) {
        cache.put(vehicleId, new CacheEntry(sidingId, stopsData));
    }

    SimplifiedStopsData get(long vehicleId) {
        CacheEntry cacheEntry = cache.get(vehicleId);
        return cacheEntry == null ? null : cacheEntry.stopsData;
    }

    void clear(long vehicleId) {
        cache.remove(vehicleId);
    }

    void clearAll() {
        cache.clear();
    }

    private record CacheEntry(long sidingId, SimplifiedStopsData stopsData) {
    }
}
