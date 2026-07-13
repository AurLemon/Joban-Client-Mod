package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.shared.mtr.RouteStopsData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;
import java.util.List;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class StopsDataMapperTest {

    @Test
    void preservesStopsSemanticsAcrossMapperConversion() {
        SimplifiedStopsData source = new SimplifiedStopsData();
        RouteStopsData routeA = new RouteStopsData(101L);
        routeA.addStop(new SimplifiedStopData("Airport", "Express", 11L, 21L, 123.5D, false, true));
        routeA.addStop(new SimplifiedStopData("Harbor", "", 12L, 22L, 456.75D, true, false));
        source.addRouteStopsData(routeA);

        RouteStopsData routeB = new RouteStopsData(202L);
        routeB.addStop(new SimplifiedStopData("Depot", "Night", 13L, 23L, 789.25D, false, false));
        source.addRouteStopsData(routeB);

        List<StopsDataPayload.RouteStopsPayload> routes = StopsDataMapper.toRoutePayloads(source);
        SimplifiedStopsData restored = StopsDataMapper.toSimplifiedStopsData(routes);

        assertEquals(2, restored.routeStopsData.size());
        assertFalse(routes.isEmpty());

        RouteStopsData restoredRouteA = restored.routeStopsData.get(0);
        assertEquals(101L, restoredRouteA.routeId);
        assertEquals(2, restoredRouteA.stops.size());
        assertStop(restoredRouteA.stops.get(0), "Airport", "Express", 11L, 21L, 123.5D, false, true);
        assertStop(restoredRouteA.stops.get(1), "Harbor", "", 12L, 22L, 456.75D, true, false);

        RouteStopsData restoredRouteB = restored.routeStopsData.get(1);
        assertEquals(202L, restoredRouteB.routeId);
        assertEquals(1, restoredRouteB.stops.size());
        assertStop(restoredRouteB.stops.get(0), "Depot", "Night", 13L, 23L, 789.25D, false, false);
    }

    @Test
    void preservesRouteSwitchoverFlagAcrossPayloadRoundTrip() {
        SimplifiedStopsData source = new SimplifiedStopsData();
        RouteStopsData route = new RouteStopsData(303L);
        route.addStop(new SimplifiedStopData("Central", "", 31L, 41L, 111D, false, true));
        route.addStop(new SimplifiedStopData("Harbor", "", 32L, 42L, 222D, false, false));
        source.addRouteStopsData(route);

        SimplifiedStopsData restored = StopsDataMapper.toSimplifiedStopsData(StopsDataMapper.toRoutePayloads(source));

        assertTrue(restored.routeStopsData.get(0).stops.get(0).routeSwitchover);
        assertFalse(restored.routeStopsData.get(0).stops.get(1).routeSwitchover);
    }

    private static void assertStop(
            SimplifiedStopData stop,
            String destination,
            String customDestination,
            long stationId,
            long platformId,
            double distance,
            boolean turnbackPlatform,
            boolean routeSwitchover) {
        assertEquals(destination, stop.destination);
        assertEquals(customDestination, stop.customDestination);
        assertEquals(stationId, stop.stationId);
        assertEquals(platformId, stop.platformId);
        assertEquals(distance, stop.distance);
        assertEquals(turnbackPlatform, stop.turnbackPlatform);
        assertEquals(routeSwitchover, stop.routeSwitchover);
    }
}
