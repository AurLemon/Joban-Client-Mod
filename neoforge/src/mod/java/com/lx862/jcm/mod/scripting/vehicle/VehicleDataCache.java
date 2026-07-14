package com.lx862.jcm.mod.scripting.vehicle;

import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.MissingMtrDataRequestPlanner;
import com.lx862.jcm.mod.networking.payload.RequestMtrDataPayload;
import com.lx862.jcm.mod.networking.payload.RequestStopsDataPayload;
import com.lx862.jcm.mod.scripting.MTRDatasetHolder;
import com.lx862.jcm.mod.shared.mtr.RouteInterchangeData;
import com.lx862.jcm.mod.shared.mtr.RouteStopsData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.mtr.client.MinecraftClientData;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Route;
import org.mtr.core.data.Siding;
import org.mtr.core.data.SimplifiedRoute;
import org.mtr.core.data.SimplifiedRoutePlatform;
import org.mtr.core.data.Station;
import org.mtr.data.VehicleExtension;
import net.minecraft.client.Minecraft;

public final class VehicleDataCache {
    public static final MTRDatasetHolder mtrData = VehicleMtrDataRegistry.mtrData;
    private static final VehicleStopsRequestTracker vehicleStopsCache = new VehicleStopsRequestTracker();
    private static final MissingMtrDataRequestTracker missingMtrDataRequestTracker = new MissingMtrDataRequestTracker();
    private static long clientTickCounter;

    public static long stopsDataByteCounter;
    public static long mtrDataByteCounter;

    private VehicleDataCache() {
    }

    public static void requestVehicleStopsData(long vehicleId, long sidingId) {
        if (!vehicleStopsCache.shouldRequest(vehicleId, sidingId, clientTickCounter)) {
            return;
        }

        vehicleStopsCache.markPending(vehicleId, sidingId, clientTickCounter);
        NeoForgeNetworking.sendToServer(new RequestStopsDataPayload(vehicleId, sidingId));
    }

    static boolean shouldRequestVehicleStopsData(long vehicleId, long sidingId) {
        return vehicleStopsCache.shouldRequest(vehicleId, sidingId, clientTickCounter);
    }

    public static void clearData() {
        clientTickCounter = 0;
        stopsDataByteCounter = 0;
        mtrDataByteCounter = 0;
        vehicleStopsCache.clearAll();
        missingMtrDataRequestTracker.clearAll();
        VehicleMtrDataRegistry.clear();
    }

    public static void putStopsDataCache(long vehicleId, SimplifiedStopsData stopsData) {
        vehicleStopsCache.put(vehicleId, 0, stopsData, clientTickCounter);
    }

    public static void putStopsDataCache(long vehicleId, long sidingId, SimplifiedStopsData stopsData) {
        vehicleStopsCache.put(vehicleId, sidingId, stopsData, clientTickCounter);
    }

    public static void clearStopsDataCache(long vehicleId) {
        vehicleStopsCache.clear(vehicleId);
    }

    public static void putMTRDataCache(MTRDatasetHolder other) {
        mtrData.addFrom(other);
        missingMtrDataRequestTracker.acknowledge(other);
    }

    public static void tick() {
        clientTickCounter++;
        boolean needRegenerateCache = false;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.getConnection() == null) {
            return;
        }

        MinecraftClientData clientData = MinecraftClientData.getInstance();

        for (int i = 0; i < mtrData.stations.size(); i++) {
            Station cached = mtrData.stations.get(i);
            Station latest = clientData.stationIdMap.get(cached.getId());
            if (latest != null && !latest.equals(cached)) {
                mtrData.stations.set(i, latest);
                needRegenerateCache = true;
            }
        }

        for (int i = 0; i < mtrData.routes.size(); i++) {
            SimplifiedRoute cached = mtrData.routes.get(i);
            SimplifiedRoute latest = clientData.simplifiedRouteIdMap.get(cached.getId());
            if (latest != null && !latest.equals(cached)) {
                mtrData.routes.set(i, latest);
                needRegenerateCache = true;
            }
        }

        for (int i = 0; i < mtrData.platforms.size(); i++) {
            Platform cached = mtrData.platforms.get(i);
            Platform latest = clientData.platformIdMap.get(cached.getId());
            if (latest != null && !latest.equals(cached)) {
                mtrData.platforms.set(i, latest);
                needRegenerateCache = true;
            }
        }

        for (int i = 0; i < mtrData.sidings.size(); i++) {
            Siding cached = mtrData.sidings.get(i);
            Siding latest = clientData.sidingIdMap.get(cached.getId());
            if (latest != null && !latest.equals(cached)) {
                mtrData.sidings.set(i, latest);
                needRegenerateCache = true;
            }
        }

        if (needRegenerateCache) {
            mtrData.generateIdMapCache();
        }

        retryPendingMtrDataRequests();
    }

    public static SimplifiedStopsData getStopsData(long vehicleId) {
        return vehicleStopsCache.get(vehicleId);
    }

    public static SimplifiedStopsData getStopsData(VehicleExtension vehicle) {
        return getStopsData(vehicle.getId());
    }

    public static FullStopsData getOrRequestFullStopsData(VehicleExtension vehicle) {
        requestVehicleStopsData(vehicle.getId(), vehicle.vehicleExtraData.getSidingId());
        FullStopsData fullStopsData = buildFullStopsData(vehicle);
        return fullStopsData != null ? fullStopsData : buildLimitedStopsData(vehicle);
    }

    public static FullStopsData buildFullStopsData(VehicleExtension vehicle) {
        SimplifiedStopsData simplifiedStopsData = getStopsData(vehicle);
        if (simplifiedStopsData == null) {
            return null;
        }

        MinecraftClientData clientData = MinecraftClientData.getInstance();
        Siding siding = VehicleMtrDataRegistry.resolveSiding(clientData, vehicle.vehicleExtraData.getSidingId());
        VehicleFullStopsReadiness readiness = new VehicleFullStopsReadiness(siding != null);
        FullStopsData stopsData = new FullStopsData(siding, readiness);
        FullStop previousRuntimeStop = null;
        SimplifiedStopData previousSimplifiedStop = null;

        for (RouteStopsData routeStopsData : simplifiedStopsData.routeStopsData) {
            long routeId = routeStopsData.routeId;
            SimplifiedRoute route = VehicleMtrDataRegistry.resolveRoute(clientData, routeId);
            readiness.require(route != null);
            stopsData.routeToRun.add(routeId);

            if (routeStopsData.stops.isEmpty()) {
                continue;
            }

            SimplifiedStopData lastStop = routeStopsData.stops.get(routeStopsData.stops.size() - 1);
            Station destinationStation = VehicleMtrDataRegistry.resolveStation(clientData, lastStop.stationId);
            readiness.require(lastStop.stationId == 0 || destinationStation != null);

            int stopIndex = 0;
            for (SimplifiedStopData simplifiedStop : routeStopsData.stops) {
                Station station = VehicleMtrDataRegistry.resolveStation(clientData, simplifiedStop.stationId);
                Platform platform = VehicleMtrDataRegistry.resolvePlatform(clientData, simplifiedStop.platformId);
                readiness.require(simplifiedStop.stationId == 0 || station != null);
                readiness.require(simplifiedStop.platformId == 0 || platform != null);
                String stationName = resolveStationName(station, platform, null);
                String customDestination = normalizeDestination(simplifiedStop.customDestination);
                String destination = resolveFullStopDestination(route, stopIndex, simplifiedStop, platform, customDestination);

                FullStop stop = new FullStop(
                        route,
                        station,
                        platform,
                        stationName,
                        destination,
                        customDestination,
                        simplifiedStop.distance,
                        simplifiedStop.turnbackPlatform);
                stop.destinationStation = destinationStation;

                if (route != null) {
                    List<SimplifiedRoutePlatform> routePlatforms = route.getPlatforms();
                    if (stopIndex < routePlatforms.size()) {
                        SimplifiedRoutePlatform routePlatform = routePlatforms.get(stopIndex);
                        routePlatform.forEach((color, names) -> names.forEach(routeName -> stop.routeInterchanges.add(new RouteInterchangeData(color, routeName))));
                    }
                }

                if (station != null) {
                    stop.connectingInterchanges.putAll(mtrData.connectingStationInterchangeMap.getOrDefault(station.getId(), new HashMap<>()));
                }

                previousRuntimeStop = VehicleRuntimeStopAssembler.appendRuntimeStop(
                        stopsData.allStops,
                        previousRuntimeStop,
                        previousSimplifiedStop,
                        stop);

                stopsData.routeStops.computeIfAbsent(routeId, ignored -> new ArrayList<>()).add(stop);
                previousSimplifiedStop = simplifiedStop;
                stopIndex++;
            }
        }

        stopsData.isFullData = readiness.isReady();
        return stopsData;
    }

    static FullStopsData buildLimitedStopsData(VehicleExtension vehicle) {
        MinecraftClientData clientData = MinecraftClientData.getInstance();
        Siding siding = VehicleMtrDataRegistry.resolveSiding(clientData, vehicle.vehicleExtraData.getSidingId());
        FullStopsData stopsData = new FullStopsData(siding, new VehicleFullStopsReadiness(false));
        List<SimplifiedRoute> candidateRoutes = new ArrayList<>();

        addRouteIfPresent(candidateRoutes, VehicleMtrDataRegistry.resolveRoute(clientData, vehicle.vehicleExtraData.getPreviousRouteId()));
        addRouteIfPresent(candidateRoutes, VehicleMtrDataRegistry.resolveRoute(clientData, vehicle.vehicleExtraData.getThisRouteId()));
        addRouteIfPresent(candidateRoutes, VehicleMtrDataRegistry.resolveRoute(clientData, vehicle.vehicleExtraData.getNextRouteId()));

        FullStop previousRuntimeStop = null;
        long previousPlatformId = 0;

        for (SimplifiedRoute route : candidateRoutes) {
            long routeId = route.getId();
            stopsData.routeToRun.add(routeId);

            List<SimplifiedRoutePlatform> routePlatforms = route.getPlatforms();
            if (routePlatforms.isEmpty()) {
                continue;
            }

            Station destinationStation = clientData.stationIdMap.get(routePlatforms.get(routePlatforms.size() - 1).getStationId());
            if (destinationStation == null) {
                destinationStation = mtrData.stationIdMap.get(routePlatforms.get(routePlatforms.size() - 1).getStationId());
            }

            for (SimplifiedRoutePlatform routePlatform : routePlatforms) {
                Station station = VehicleMtrDataRegistry.resolveStation(clientData, routePlatform.getStationId());
                Platform platform = VehicleMtrDataRegistry.resolvePlatform(clientData, routePlatform.getPlatformId());
                String stationName = resolveStationName(station, platform, routePlatform.getStationName());
                String destination = normalizeDestination(routePlatform.getDestination());
                if (destination.isEmpty()) {
                    destination = resolveStationName(destinationStation, null, null);
                }

                FullStop stop = new FullStop(
                        route,
                        station,
                        platform,
                        stationName,
                        destination,
                        "",
                        -1,
                        false);
                stop.destinationStation = destinationStation;

                routePlatform.forEach((color, names) -> names.forEach(routeName -> stop.routeInterchanges.add(new RouteInterchangeData(color, routeName))));

                if (station != null) {
                    station.getInterchangeStationNameToColorToRouteNamesMap(true).forEach((interchangeStationName, interchanges) -> {
                        if (interchangeStationName.equals(station.getName())) {
                            return;
                        }

                        List<RouteInterchangeData> connecting = stop.connectingInterchanges.computeIfAbsent(interchangeStationName, ignored -> new ArrayList<>());
                        interchanges.forEach((color, routeNames) -> routeNames.forEach(routeName -> connecting.add(new RouteInterchangeData(color, routeName))));
                    });
                }

                int previousStopCount = stopsData.allStops.size();
                VehicleStopRouteSwitchoverHelper.appendStopWithRouteSwitchover(
                        stopsData.allStops,
                        stop,
                        previousPlatformId,
                        routePlatform.getPlatformId(),
                        (previousStop, currentStop) -> {
                            previousStop.roundUpRoute = currentStop;
                            previousStop.reverseAtPlatform = true;
                            previousStop.isRouteSwitchoverStop = true;
                        });
                if (stopsData.allStops.size() > previousStopCount) {
                    previousRuntimeStop = stop;
                }

                stopsData.routeStops.computeIfAbsent(routeId, ignored -> new ArrayList<>()).add(stop);
                previousPlatformId = routePlatform.getPlatformId();
            }
        }

        stopsData.isFullData = false;
        return stopsData;
    }

    private static void addRouteIfPresent(List<SimplifiedRoute> routes, SimplifiedRoute route) {
        if (route != null && !routes.contains(route)) {
            routes.add(route);
        }
    }

    private static String resolveFullStopDestination(
            SimplifiedRoute route,
            int stopIndex,
            SimplifiedStopData simplifiedStop,
            Platform platform,
            String customDestination) {
        String destination = normalizeDestination(simplifiedStop.destination);
        if (!destination.isEmpty()) {
            return destination;
        }
        if (!customDestination.isEmpty()) {
            return customDestination;
        }
        if (route != null) {
            List<SimplifiedRoutePlatform> routePlatforms = route.getPlatforms();
            if (stopIndex >= 0 && stopIndex < routePlatforms.size()) {
                String routePlatformDestination = normalizeDestination(routePlatforms.get(stopIndex).getDestination());
                if (!routePlatformDestination.isEmpty()) {
                    return routePlatformDestination;
                }
            }
        }
        return resolveStationName(null, platform, null);
    }

    private static String resolveStationName(Station station, Platform platform, String explicitName) {
        if (station != null) {
            String stationName = normalizeDestination(station.getName());
            if (!stationName.isEmpty()) {
                return stationName;
            }
        }
        String explicitStationName = normalizeDestination(explicitName);
        if (!explicitStationName.isEmpty()) {
            return explicitStationName;
        }
        if (platform != null) {
            String platformStationName = normalizeDestination(platform.getStationName());
            if (!platformStationName.isEmpty()) {
                return platformStationName;
            }
            String platformName = normalizeDestination(platform.getName());
            if (!platformName.isEmpty()) {
                return platformName;
            }
        }
        return "";
    }

    private static String normalizeDestination(String value) {
        if (value == null || Route.destinationIsReset(value)) {
            return "";
        }
        return value;
    }

    public static void requestMissingMtrData(SimplifiedStopsData stopsData, long sidingId) {
        MissingMtrDataRequestPlanner.MissingIds missingIds =
                MissingMtrDataRequestPlanner.compute(stopsData, sidingId, mtrData);
        missingIds = MissingMtrDataRequestPlanner.filterResolvedByLiveData(missingIds, MinecraftClientData.getInstance());
        MissingMtrDataRequestPlanner.MissingIds filteredMissingIds =
                missingMtrDataRequestTracker.filterMissing(missingIds, mtrData, clientTickCounter);
        if (filteredMissingIds.isEmpty()) {
            return;
        }

        missingMtrDataRequestTracker.markRequested(filteredMissingIds, clientTickCounter);
        NeoForgeNetworking.sendToServer(new RequestMtrDataPayload(
                filteredMissingIds.stationIds(),
                filteredMissingIds.sidingIds(),
                filteredMissingIds.routeIds(),
                filteredMissingIds.platformIds()));
    }

    private static void retryPendingMtrDataRequests() {
        vehicleStopsCache.forEachCompleted((vehicleId, sidingId, stopsData) -> requestMissingMtrData(stopsData, sidingId));
    }

    public static final class FullStopsData {
        public final List<FullStop> allStops = new ArrayList<>();
        public final Map<Long, List<FullStop>> routeStops = new HashMap<>();
        public final List<Long> routeToRun = new ArrayList<>();
        public final Siding siding;
        public boolean isFullData;

        public FullStopsData(Siding siding, VehicleFullStopsReadiness readiness) {
            this.siding = siding;
            this.isFullData = readiness.isReady();
        }
    }

    public static final class FullStop {
        public final SimplifiedRoute route;
        public final Station station;
        public final Platform platform;
        public final String stationName;
        public final String destination;
        public final String customDestination;
        public final double distance;
        public final boolean turnbackPlatform;
        public Station destinationStation;
        public FullStop roundUpRoute;
        public boolean reverseAtPlatform;
        public boolean isRouteSwitchoverStop;
        public final List<RouteInterchangeData> routeInterchanges = new ArrayList<>();
        public final Map<String, List<RouteInterchangeData>> connectingInterchanges = new HashMap<>();

        public FullStop(
                SimplifiedRoute route,
                Station station,
                Platform platform,
                String stationName,
                String destination,
                String customDestination,
                double distance,
                boolean turnbackPlatform) {
            this.route = route;
            this.station = station;
            this.platform = platform;
            this.stationName = stationName;
            this.destination = destination;
            this.customDestination = customDestination;
            this.distance = distance;
            this.turnbackPlatform = turnbackPlatform;
        }
    }
}
