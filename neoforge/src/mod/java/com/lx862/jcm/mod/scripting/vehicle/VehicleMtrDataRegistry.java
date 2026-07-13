package com.lx862.jcm.mod.scripting.vehicle;

import com.lx862.jcm.mod.scripting.MTRDatasetHolder;
import org.mtr.client.MinecraftClientData;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Siding;
import org.mtr.core.data.SimplifiedRoute;
import org.mtr.core.data.Station;

public final class VehicleMtrDataRegistry {
    public static final MTRDatasetHolder mtrData = new MTRDatasetHolder();

    private VehicleMtrDataRegistry() {
    }

    public static void clear() {
        mtrData.stations.clear();
        mtrData.platforms.clear();
        mtrData.routes.clear();
        mtrData.sidings.clear();
        mtrData.stationIdMap.clear();
        mtrData.platformIdMap.clear();
        mtrData.routeIdMap.clear();
        mtrData.sidingIdMap.clear();
        mtrData.connectingStationInterchangeMap.clear();
    }

    public static Station resolveStation(MinecraftClientData clientData, long stationId) {
        Station station = clientData.stationIdMap.get(stationId);
        return station != null ? station : mtrData.stationIdMap.get(stationId);
    }

    public static Platform resolvePlatform(MinecraftClientData clientData, long platformId) {
        Platform platform = clientData.platformIdMap.get(platformId);
        return platform != null ? platform : mtrData.platformIdMap.get(platformId);
    }

    public static SimplifiedRoute resolveRoute(MinecraftClientData clientData, long routeId) {
        SimplifiedRoute route = clientData.simplifiedRouteIdMap.get(routeId);
        return route != null ? route : mtrData.routeIdMap.get(routeId);
    }

    public static Siding resolveSiding(MinecraftClientData clientData, long sidingId) {
        Siding siding = clientData.sidingIdMap.get(sidingId);
        return siding != null ? siding : mtrData.sidingIdMap.get(sidingId);
    }
}
