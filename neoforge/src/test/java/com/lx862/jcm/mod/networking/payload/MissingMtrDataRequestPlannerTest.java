package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.scripting.MTRDatasetHolder;
import com.lx862.jcm.mod.shared.mtr.RouteStopsData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;
import java.util.HashMap;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MissingMtrDataRequestPlannerTest {

    @Test
    void computesOnlyIdsMissingFromCache() {
        SimplifiedStopsData data = new SimplifiedStopsData();
        RouteStopsData routeA = new RouteStopsData(101L);
        routeA.addStop(new SimplifiedStopData("Airport", "", 11L, 21L, 10D, false, false));
        routeA.addStop(new SimplifiedStopData("Harbor", "", 11L, 22L, 20D, false, false));
        data.addRouteStopsData(routeA);

        RouteStopsData routeB = new RouteStopsData(202L);
        routeB.addStop(new SimplifiedStopData("Depot", "", 12L, 23L, 30D, true, false));
        data.addRouteStopsData(routeB);

        MTRDatasetHolder cache = new MTRDatasetHolder();
        cache.stationIdMap.put(11L, null);
        cache.routeIdMap.put(101L, null);
        cache.platformIdMap.put(21L, null);
        cache.platformIdMap.put(23L, null);

        MissingMtrDataRequestPlanner.MissingIds missingIds = MissingMtrDataRequestPlanner.compute(data, 303L, cache);

        assertFalse(missingIds.isEmpty());
        assertArrayEquals(new long[]{12L}, missingIds.stationIds());
        assertArrayEquals(new long[]{303L}, missingIds.sidingIds());
        assertArrayEquals(new long[]{202L}, missingIds.routeIds());
        assertArrayEquals(new long[]{22L}, missingIds.platformIds());
    }

    @Test
    void returnsEmptyWhenEverythingAlreadyCached() {
        SimplifiedStopsData data = new SimplifiedStopsData();
        RouteStopsData route = new RouteStopsData(101L);
        route.addStop(new SimplifiedStopData("Airport", "", 11L, 21L, 10D, false, false));
        data.addRouteStopsData(route);

        MTRDatasetHolder cache = new MTRDatasetHolder();
        cache.stationIdMap.put(11L, null);
        cache.routeIdMap.put(101L, null);
        cache.platformIdMap.put(21L, null);
        cache.sidingIdMap.put(303L, null);

        MissingMtrDataRequestPlanner.MissingIds missingIds = MissingMtrDataRequestPlanner.compute(data, 303L, cache);

        assertTrue(missingIds.isEmpty());
        assertArrayEquals(new long[0], missingIds.stationIds());
        assertArrayEquals(new long[0], missingIds.sidingIds());
        assertArrayEquals(new long[0], missingIds.routeIds());
        assertArrayEquals(new long[0], missingIds.platformIds());
    }

    @Test
    void ignoresZeroIdsFromIncompleteStops() {
        SimplifiedStopsData data = new SimplifiedStopsData();
        RouteStopsData route = new RouteStopsData(0L);
        route.addStop(new SimplifiedStopData("Airport", "", 0L, 0L, 10D, false, false));
        data.addRouteStopsData(route);

        MTRDatasetHolder cache = new MTRDatasetHolder();

        MissingMtrDataRequestPlanner.MissingIds missingIds = MissingMtrDataRequestPlanner.compute(data, 0L, cache);

        assertTrue(missingIds.isEmpty());
        assertArrayEquals(new long[0], missingIds.stationIds());
        assertArrayEquals(new long[0], missingIds.sidingIds());
        assertArrayEquals(new long[0], missingIds.routeIds());
        assertArrayEquals(new long[0], missingIds.platformIds());
    }
}
