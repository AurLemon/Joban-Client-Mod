package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.shared.mtr.RouteStopsData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;
import java.util.ArrayList;
import java.util.List;

public final class StopsDataMapper {
    private StopsDataMapper() {
    }

    public static List<StopsDataPayload.RouteStopsPayload> toRoutePayloads(SimplifiedStopsData data) {
        List<StopsDataPayload.RouteStopsPayload> routes = new ArrayList<>();
        for (RouteStopsData routeStopsData : data.routeStopsData) {
            List<StopsDataPayload.StopPayload> stops = new ArrayList<>();
            for (SimplifiedStopData stop : routeStopsData.stops) {
                stops.add(new StopsDataPayload.StopPayload(
                        stop.stationId,
                        stop.platformId,
                        stop.distance,
                        stop.destination,
                        stop.customDestination,
                        stop.turnbackPlatform,
                        stop.routeSwitchover));
            }
            routes.add(new StopsDataPayload.RouteStopsPayload(routeStopsData.routeId, stops));
        }
        return routes;
    }

    public static SimplifiedStopsData toSimplifiedStopsData(List<StopsDataPayload.RouteStopsPayload> routes) {
        SimplifiedStopsData data = new SimplifiedStopsData();
        for (StopsDataPayload.RouteStopsPayload route : routes) {
            RouteStopsData routeStopsData = new RouteStopsData(route.routeId());
            for (StopsDataPayload.StopPayload stop : route.stops()) {
                routeStopsData.addStop(new SimplifiedStopData(
                        stop.destination(),
                        stop.customDestination(),
                        stop.stationId(),
                        stop.platformId(),
                        stop.distance(),
                        stop.turnbackPlatform(),
                        stop.routeSwitchover()));
            }
            data.addRouteStopsData(routeStopsData);
        }
        return data;
    }
}
