package com.lx862.jcm.mod.scripting.vehicle;

import java.util.ArrayList;
import java.util.List;

final class VehicleRuntimeStopSnapshotBuilder {

    private VehicleRuntimeStopSnapshotBuilder() {
    }

    static StopSnapshot build(int routeCount, List<SourceStop> sourceStops, boolean fullStopsReady) {
        List<VehicleRuntimeBridge.VehicleRuntimeStop> runtimeStops = new ArrayList<>(sourceStops.size());
        for (SourceStop sourceStop : sourceStops) {
            runtimeStops.add(new VehicleRuntimeBridge.VehicleRuntimeStop(
                    sourceStop.routeId(),
                    sourceStop.stationId(),
                    sourceStop.platformId(),
                    sourceStop.stationName(),
                    sourceStop.destination(),
                    sourceStop.customDestination(),
                    sourceStop.destinationStationName(),
                    sourceStop.distance(),
                    sourceStop.turnbackPlatform(),
                    sourceStop.routeSwitchover(),
                    sourceStop.reverseAtPlatform(),
                    sourceStop.roundUpRouteId(),
                    sourceStop.roundUpRoutePlatformId(),
                    sourceStop.roundUpRouteStationName(),
                    sourceStop.routeInterchanges(),
                    sourceStop.connectingInterchanges()));
        }

        return new StopSnapshot(routeCount, runtimeStops.size(), fullStopsReady, List.copyOf(runtimeStops));
    }

    record SourceStop(
            long routeId,
            long stationId,
            long platformId,
            String stationName,
            String destination,
            String customDestination,
            String destinationStationName,
            double distance,
            boolean turnbackPlatform,
            boolean routeSwitchover,
            boolean reverseAtPlatform,
            long roundUpRouteId,
            long roundUpRoutePlatformId,
            String roundUpRouteStationName,
            List<com.lx862.jcm.mod.shared.mtr.RouteInterchangeData> routeInterchanges,
            java.util.Map<String, java.util.List<com.lx862.jcm.mod.shared.mtr.RouteInterchangeData>> connectingInterchanges) {
        SourceStop(
                long routeId,
                long stationId,
                long platformId,
                String stationName,
                String destination,
                String customDestination,
                double distance,
                boolean turnbackPlatform,
                boolean routeSwitchover) {
            this(
                    routeId,
                    stationId,
                    platformId,
                    stationName,
                    destination,
                    customDestination,
                    "",
                    distance,
                    turnbackPlatform,
                    routeSwitchover,
                    false,
                    0,
                    0,
                    "",
                    List.of(),
                    java.util.Map.of());
        }
    }

    record StopSnapshot(
            int routeCount,
            int stopCount,
            boolean fullStopsReady,
            List<VehicleRuntimeBridge.VehicleRuntimeStop> stops) {
    }
}
