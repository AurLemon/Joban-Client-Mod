package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.shared.mtr.RouteStopsData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;

public final class StopsDataRouteSwitchoverMarker {

    private StopsDataRouteSwitchoverMarker() {
    }

    public static void mark(SimplifiedStopsData simplifiedStopsData) {
        RouteStopsData previousRouteStopsData = null;
        for (RouteStopsData mappedRouteStopsData : simplifiedStopsData.routeStopsData) {
            if (previousRouteStopsData != null && !previousRouteStopsData.stops.isEmpty() && !mappedRouteStopsData.stops.isEmpty()) {
                SimplifiedStopData previousStop = previousRouteStopsData.stops.get(previousRouteStopsData.stops.size() - 1);
                SimplifiedStopData currentStop = mappedRouteStopsData.stops.get(0);
                if (previousStop.platformId == currentStop.platformId) {
                    previousRouteStopsData.stops.set(
                            previousRouteStopsData.stops.size() - 1,
                            new SimplifiedStopData(
                                    previousStop.destination,
                                    previousStop.customDestination,
                                    previousStop.stationId,
                                    previousStop.platformId,
                                    previousStop.distance,
                                    previousStop.turnbackPlatform,
                                    true));
                }
            }
            previousRouteStopsData = mappedRouteStopsData;
        }
    }
}
