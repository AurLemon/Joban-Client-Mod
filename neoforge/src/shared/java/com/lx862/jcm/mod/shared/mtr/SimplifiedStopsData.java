package com.lx862.jcm.mod.shared.mtr;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

public final class SimplifiedStopsData {
    public final List<RouteStopsData> routeStopsData = new ArrayList<>();

    public void addRouteStopsData(RouteStopsData routeStopsData) {
        this.routeStopsData.add(routeStopsData);
    }

    @Override
    public String toString() {
        return String.format(
                "SimplifiedStopsData[routeStopsData=\n%s\n]",
                routeStopsData.stream().map(RouteStopsData::toString).collect(Collectors.joining("\n")));
    }
}
