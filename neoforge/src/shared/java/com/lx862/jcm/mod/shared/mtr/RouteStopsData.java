package com.lx862.jcm.mod.shared.mtr;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class RouteStopsData {
    public final long routeId;
    public final List<SimplifiedStopData> stops = new ArrayList<>();

    public RouteStopsData(long routeId) {
        this.routeId = routeId;
    }

    public void addStop(SimplifiedStopData stop) {
        stops.add(stop);
    }

    @Override
    public String toString() {
        return String.format(
                "RouteStopsData[routeId=%d, stopsData=\n%s\n]",
                routeId,
                stops.stream().map(SimplifiedStopData::toString).collect(Collectors.joining("\n")));
    }
}
