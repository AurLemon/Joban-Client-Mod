package com.lx862.jcm.mod.scripting.vehicle;

import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;
import java.util.HashMap;
import java.util.Map;

final class VehicleStopsRequestTracker {
    static final long PENDING_RETRY_TICKS = 40;
    private final Map<Long, CacheEntry> cache = new HashMap<>();

    boolean shouldRequest(long vehicleId, long sidingId, long currentTick) {
        CacheEntry cacheEntry = cache.get(vehicleId);
        if (cacheEntry == null || cacheEntry.sidingId != sidingId) {
            return true;
        }

        return cacheEntry.stopsData == null && currentTick - cacheEntry.requestedAtTick >= PENDING_RETRY_TICKS;
    }

    void markPending(long vehicleId, long sidingId, long currentTick) {
        cache.put(vehicleId, new CacheEntry(sidingId, null, currentTick));
    }

    void put(long vehicleId, long sidingId, SimplifiedStopsData stopsData, long currentTick) {
        cache.put(vehicleId, new CacheEntry(sidingId, stopsData, currentTick));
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

    void forEachCompleted(CachedStopsConsumer consumer) {
        cache.forEach((vehicleId, cacheEntry) -> {
            if (cacheEntry.stopsData != null) {
                consumer.accept(vehicleId, cacheEntry.sidingId, cacheEntry.stopsData);
            }
        });
    }

    @FunctionalInterface
    interface CachedStopsConsumer {
        void accept(long vehicleId, long sidingId, SimplifiedStopsData stopsData);
    }

    private record CacheEntry(long sidingId, SimplifiedStopsData stopsData, long requestedAtTick) {
    }
}
