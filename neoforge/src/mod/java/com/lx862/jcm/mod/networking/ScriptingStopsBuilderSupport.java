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
        String destination = route.getDestination(routePlatformIndex);
        String customDestination = routePlatformData.getCustomDestination();

        return createStop(
                destination,
                customDestination,
                stationId,
                platformId,
                distance,
                turnbackPlatform);
    }
}
