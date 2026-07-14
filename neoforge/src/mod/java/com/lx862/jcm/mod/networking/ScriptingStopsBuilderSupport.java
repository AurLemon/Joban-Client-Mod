package com.lx862.jcm.mod.networking;

import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Route;
import org.mtr.core.data.RoutePlatformData;

final class ScriptingStopsBuilderSupport {
    private ScriptingStopsBuilderSupport() {
    }

    static SimplifiedStopData createStop(
            String destination,
            String customDestination,
            long stationId,
            long platformId,
            double distance,
            boolean turnbackPlatform) {
        return new SimplifiedStopData(
                destination,
                customDestination,
                stationId,
                platformId,
                distance,
                turnbackPlatform,
                false);
    }

    static SimplifiedStopData createStop(Route route, RoutePlatformData routePlatformData, int routePlatformIndex, double distance, boolean turnbackPlatform) {
        Platform platform = routePlatformData.getPlatform();
        long platformId = platform.getId();
        long stationId = platform.area == null ? 0 : platform.area.getId();
        String customDestination = normalizeDestination(routePlatformData.getCustomDestination());
        String destination = normalizeDestination(route.getDestination(routePlatformIndex));
        if (destination.isEmpty()) {
            destination = customDestination;
        }
        if (destination.isEmpty()) {
            destination = normalizeDestination(platform.getStationName());
        }
        if (destination.isEmpty()) {
            destination = normalizeDestination(platform.getName());
        }

        return createStop(
                destination,
                customDestination,
                stationId,
                platformId,
                distance,
                turnbackPlatform);
    }

    private static String normalizeDestination(String destination) {
        if (destination == null || Route.destinationIsReset(destination)) {
            return "";
        }
        return destination;
    }
}
