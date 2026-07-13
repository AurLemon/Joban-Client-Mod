package com.lx862.jcm.mod.scripting.vehicle;

import com.lx862.jcm.mod.networking.payload.MissingMtrDataRequestPlanner;
import com.lx862.jcm.mod.scripting.MTRDatasetHolder;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MissingMtrDataRequestTrackerTest {

    @Test
    void filtersOutRecentlyRequestedIdsUntilRetryWindowExpires() {
        MissingMtrDataRequestTracker tracker = new MissingMtrDataRequestTracker();
        MTRDatasetHolder cache = new MTRDatasetHolder();
        MissingMtrDataRequestPlanner.MissingIds missingIds =
                new MissingMtrDataRequestPlanner.MissingIds(new long[]{11L}, new long[]{22L}, new long[]{33L}, new long[]{44L});

        MissingMtrDataRequestPlanner.MissingIds firstRequest = tracker.filterMissing(missingIds, cache, 10L);
        tracker.markRequested(firstRequest, 10L);

        assertArrayEquals(new long[]{11L}, firstRequest.stationIds());
        assertArrayEquals(new long[]{22L}, firstRequest.sidingIds());
        assertArrayEquals(new long[]{33L}, firstRequest.routeIds());
        assertArrayEquals(new long[]{44L}, firstRequest.platformIds());

        MissingMtrDataRequestPlanner.MissingIds suppressed =
                tracker.filterMissing(missingIds, cache, 10L + MissingMtrDataRequestTracker.PENDING_RETRY_TICKS - 1);

        assertTrue(suppressed.isEmpty());

        MissingMtrDataRequestPlanner.MissingIds retried =
                tracker.filterMissing(missingIds, cache, 10L + MissingMtrDataRequestTracker.PENDING_RETRY_TICKS);

        assertArrayEquals(new long[]{11L}, retried.stationIds());
        assertArrayEquals(new long[]{22L}, retried.sidingIds());
        assertArrayEquals(new long[]{33L}, retried.routeIds());
        assertArrayEquals(new long[]{44L}, retried.platformIds());
    }

    @Test
    void acknowledgeClearsSatisfiedIdsButKeepsUnresolvedOnes() {
        MissingMtrDataRequestTracker tracker = new MissingMtrDataRequestTracker();
        MTRDatasetHolder cache = new MTRDatasetHolder();
        MissingMtrDataRequestPlanner.MissingIds missingIds =
                new MissingMtrDataRequestPlanner.MissingIds(new long[]{11L, 12L}, new long[]{21L}, new long[]{31L}, new long[]{41L, 42L});

        tracker.markRequested(missingIds, 50L);

        MTRDatasetHolder received = new MTRDatasetHolder();
        received.stationIdMap.put(11L, null);
        received.sidingIdMap.put(21L, null);
        received.routeIdMap.put(31L, null);
        received.platformIdMap.put(41L, null);

        tracker.acknowledge(received);
        cache.stationIdMap.put(11L, null);
        cache.sidingIdMap.put(21L, null);
        cache.routeIdMap.put(31L, null);
        cache.platformIdMap.put(41L, null);

        MissingMtrDataRequestPlanner.MissingIds filtered =
                tracker.filterMissing(missingIds, cache, 50L + MissingMtrDataRequestTracker.PENDING_RETRY_TICKS);

        assertArrayEquals(new long[]{12L}, filtered.stationIds());
        assertArrayEquals(new long[0], filtered.sidingIds());
        assertArrayEquals(new long[0], filtered.routeIds());
        assertArrayEquals(new long[]{42L}, filtered.platformIds());
    }

    @Test
    void filtersOutIdsAlreadyPresentInCache() {
        MissingMtrDataRequestTracker tracker = new MissingMtrDataRequestTracker();
        MTRDatasetHolder cache = new MTRDatasetHolder();
        cache.stationIdMap.put(11L, null);
        cache.sidingIdMap.put(22L, null);
        cache.routeIdMap.put(33L, null);
        cache.platformIdMap.put(44L, null);

        MissingMtrDataRequestPlanner.MissingIds filtered = tracker.filterMissing(
                new MissingMtrDataRequestPlanner.MissingIds(new long[]{11L}, new long[]{22L}, new long[]{33L}, new long[]{44L}),
                cache,
                0L);

        assertTrue(filtered.isEmpty());
    }
}
