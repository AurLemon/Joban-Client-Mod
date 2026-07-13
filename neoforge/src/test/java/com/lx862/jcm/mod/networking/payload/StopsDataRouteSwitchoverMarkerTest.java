package com.lx862.jcm.mod.networking.payload;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lx862.jcm.mod.shared.mtr.RouteStopsData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;
import org.junit.jupiter.api.Test;

class StopsDataRouteSwitchoverMarkerTest {

    @Test
    void marksPreviousRouteTerminalStopWhenNextRouteStartsAtSamePlatform() {
        SimplifiedStopsData data = new SimplifiedStopsData();

        RouteStopsData routeA = new RouteStopsData(101L);
        routeA.addStop(new SimplifiedStopData("Airport", "", 11L, 21L, 10D, false, false));
        data.addRouteStopsData(routeA);

        RouteStopsData routeB = new RouteStopsData(202L);
        routeB.addStop(new SimplifiedStopData("Depot", "", 12L, 21L, 20D, false, false));
        data.addRouteStopsData(routeB);

        StopsDataRouteSwitchoverMarker.mark(data);

        assertTrue(data.routeStopsData.get(0).stops.get(0).routeSwitchover);
        assertFalse(data.routeStopsData.get(1).stops.get(0).routeSwitchover);
    }

    @Test
    void leavesStopsUntouchedWhenPlatformsDoNotRepeatAcrossRoutes() {
        SimplifiedStopsData data = new SimplifiedStopsData();

        RouteStopsData routeA = new RouteStopsData(101L);
        routeA.addStop(new SimplifiedStopData("Airport", "", 11L, 21L, 10D, false, false));
        data.addRouteStopsData(routeA);

        RouteStopsData routeB = new RouteStopsData(202L);
        routeB.addStop(new SimplifiedStopData("Depot", "", 12L, 22L, 20D, false, false));
        data.addRouteStopsData(routeB);

        StopsDataRouteSwitchoverMarker.mark(data);

        assertFalse(data.routeStopsData.get(0).stops.get(0).routeSwitchover);
        assertFalse(data.routeStopsData.get(1).stops.get(0).routeSwitchover);
    }
}
