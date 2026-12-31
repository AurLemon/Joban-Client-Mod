package com.lx862.mtrscripting.mod.impl.mtr.vehicle;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.annotation.ValueNullable;
import com.lx862.jcm.mod.shared.vehicle.VehicleRouteResolutionHelper;
import com.lx862.jcm.mod.shared.vehicle.VehicleStopDisplayHelper;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import net.minecraft.world.phys.AABB;
import org.mtr.core.data.*;
import org.mtr.core.tool.Utilities;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.client.MinecraftClientData;
import org.mtr.client.VehicleRidingMovement;
import org.mtr.data.VehicleExtension;
import org.mtr.render.PositionAndRotation;
import org.mtr.render.RenderVehicleHelper;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.lx862.jcm.mixin.modded.mtr.VehicleSchemaAccessor;
import java.util.stream.Collectors;

public class VehicleWrapper {
    private static final int FULL_NOTCH_LEVEL = 5;
    protected final VehicleExtension vehicleExtension;
    protected final StopsData stopsData;
    protected final ObjectArrayList<PositionAndRotation> posAndRotations;
    public final boolean[] doorLeftOpen;
    public final boolean[] doorRightOpen;
    private final java.util.BitSet renderedCars;

    public VehicleWrapper(VehicleDataFetchMode dataFetchMode, VehicleExtension vehicleExtension) {
        this.vehicleExtension = vehicleExtension;
        this.doorLeftOpen = new boolean[getCarCount()];
        this.doorRightOpen = new boolean[getCarCount()];
        this.renderedCars = VehicleVisibility.snapshot(vehicleExtension.getId());
        posAndRotations = vehicleExtension.getSmoothedVehicleCarsAndPositions(0).stream()
                .map(vehicleCarAndPosition -> {
                    final ObjectArrayList<PositionAndRotation> bogiePositions = vehicleCarAndPosition.right()
                            .stream()
                            .map(bogiePosition -> new PositionAndRotation(
                                    bogiePosition.positionAndTiltAngle1().position(),
                                    bogiePosition.positionAndTiltAngle2().position(),
                                    bogiePosition.positionAndTiltAngle1().tiltAngle(),
                                    bogiePosition.positionAndTiltAngle2().tiltAngle(),
                                    true))
                            .collect(Collectors.toCollection(ObjectArrayList::new));
                    return new PositionAndRotation(bogiePositions, vehicleCarAndPosition.left(), vehicleExtension.getTransportMode().hasPitchAscending || vehicleExtension.getTransportMode().hasPitchDescending);
                })
                .collect(Collectors.toCollection(ObjectArrayList::new));

        for(int i = 0; i < Math.min(getCarCount(), posAndRotations.size()); i++) {
            PositionAndRotation posAndRotation = posAndRotations.get(i);
            double halfWidth = getWidth(i) / 2;
            double halfLength = getLength(i) / 2;

            this.doorLeftOpen[i] = getDoorValue() > 0 && RenderVehicleHelper.canOpenDoors(new AABB(-halfWidth - 0.1, -1, -halfLength, -halfWidth, 1, halfLength), posAndRotation, ignored -> {});
            this.doorRightOpen[i] = getDoorValue() > 0 && RenderVehicleHelper.canOpenDoors(new AABB(halfWidth, -1, -halfLength, halfWidth + 0.1, 1, halfLength), posAndRotation, ignored -> {});
        }

        this.stopsData = StopsData.constructData(dataFetchMode, vehicleExtension);
    }

    public List<Stop> getStops() {
        return stopsData.allStops;
    }

    public List<Stop> getThisRouteStops() {
        int run = currentRun();
        return run < 0 ? List.of() : stopsData.runs.get(run);
    }

    public List<Stop> getNextRouteStops() {
        int run = currentRun();
        return run < 0 || run + 1 >= stopsData.runs.size() ? List.of() : stopsData.runs.get(run + 1);
    }

    private int currentRun() {
        List<Stop> stops = getStops();
        if (!stops.isEmpty()) {
            int index = Math.clamp(getNextStopIndex(stops), 0, stops.size() - 1);
            Integer run = stopsData.runByStop.get(stops.get(index));
            if (run != null && (isStopsDataFetched() || stopsData.routeToRun.getLong(run) == getThisRouteId())) return run;
        }
        return stopsData.routeToRun.indexOf(getThisRouteId());
    }

    public int getNextStopIndex(List<Stop> stops) {
        return getNextStopIndex(stops, 0.5);
    }

    public int getNextStopIndex(List<Stop> stops, double overrunTolerance) {
        return VehicleStopDisplayHelper.findNextDisplayStopIndex(
                stops,
                getRailProgress(),
                getThisPlatformId(),
                overrunTolerance);
    }

    public boolean isStopsDataFetched() {
        return stopsData.isFullData;
    }

    /** Whether stops data (Including MTR data) are fully fetched.
    HACK for existing MTR 3 scripts, not for use by scripts. */
    public boolean isStopsDataFullyFetched() {
        if(!isStopsDataFetched()) return false;

        for(Stop stop : stopsData.allStops) {
            if(stop.platform == null) return false; // Use platform as a measure, since that will never be null if fetched.
        }
        return true;
    }

    protected long getThisRouteId() {
        long fallbackRouteId = vehicleExtension.vehicleExtraData.getThisRouteId();
        return VehicleRouteResolutionHelper.resolveCurrentRouteId(
                fallbackRouteId,
                getStops(),
                isStopsDataFetched(),
                getThisPlatformId(),
                getRailProgress());
    }

    protected List<Stop> getRouteStops(long routeId) {
        List<Stop> stops = stopsData.routeStops.get(routeId);
        return stops == null ? List.of() : stops;
    }

    protected int findNextStopIndex(double overrunTolerance, double currentRailProgress, List<Stop> stops) {
        return VehicleStopDisplayHelper.findNextDisplayStopIndex(
                stops,
                currentRailProgress,
                getThisPlatformId(),
                overrunTolerance);
    }

    protected long getThisPlatformId() {
        return vehicleExtension.vehicleExtraData.getThisPlatformId();
    }

    private static int findNextStopIndex(List<Stop> stops, double railProgress, long currentPlatformId) {
        boolean distanceAvailable = !stops.isEmpty() && stops.get(0).distance >= 0;

        if (distanceAvailable) {
            int stopIndex = 0;
            for (Stop stop : stops) {
                if (railProgress > stop.distance) {
                    stopIndex++;
                } else {
                    break;
                }
            }
            return stopIndex;
        }

        if (currentPlatformId != 0) {
            for (int i = 0; i < stops.size(); i++) {
                Stop stop = stops.get(i);
                if (stop.platform != null && stop.platform.getId() == currentPlatformId) {
                    return i;
                }
            }
        }

        return -1;
    }

    private static Stop findNextNonSwitchoverStop(List<Stop> stops, int startIndex) {
        if (startIndex < 0 || startIndex >= stops.size()) {
            return null;
        }

        for (int i = startIndex; i < stops.size(); i++) {
            Stop stop = stops.get(i);
            if (!stop.isRouteSwitchoverStop) {
                return stop;
            }
        }

        return null;
    }

    private static int findNextNonSwitchoverStopIndex(List<Stop> stops, int startIndex) {
        if (startIndex < 0 || startIndex >= stops.size()) {
            return -1;
        }

        for (int i = startIndex; i < stops.size(); i++) {
            if (!stops.get(i).isRouteSwitchoverStop) {
                return i;
            }
        }

        return -1;
    }

    private static Stop findFirstNonSwitchoverStop(List<Stop> stops) {
        return findNextNonSwitchoverStop(stops, 0);
    }

    private static Stop findLastNonSwitchoverStop(List<Stop> stops) {
        for (int i = stops.size() - 1; i >= 0; i--) {
            Stop stop = stops.get(i);
            if (!stop.isRouteSwitchoverStop) {
                return stop;
            }
        }

        return null;
    }

    private static int findLastNonSwitchoverStopIndex(List<Stop> stops) {
        for (int i = stops.size() - 1; i >= 0; i--) {
            if (!stops.get(i).isRouteSwitchoverStop) {
                return i;
            }
        }

        return -1;
    }

    private static Stop findEffectiveCurrentPlatformStop(List<Stop> stops, long currentPlatformId, double railProgress) {
        if (currentPlatformId == 0) {
            return null;
        }

        Stop bestStop = null;
        double bestRemainingDistance = Double.POSITIVE_INFINITY;
        for (Stop stop : stops) {
            if (stop.isRouteSwitchoverStop || stop.platform == null || stop.platform.getId() != currentPlatformId) {
                continue;
            }

            if (stop.distance < 0) {
                if (bestStop == null) {
                    bestStop = stop;
                }
                continue;
            }

            double remainingDistance = stop.distance - railProgress;
            if (remainingDistance < 0) {
                continue;
            }

            if (bestStop == null || remainingDistance < bestRemainingDistance) {
                bestStop = stop;
                bestRemainingDistance = remainingDistance;
            }
        }

        return bestStop;
    }

    @ApiInternal
    public static class StopsData {
        public final ObjectArrayList<Stop> allStops;
        public final ObjectArrayList<Stop> allStopsNextRoute;
        public final Long2ObjectOpenHashMap<List<Stop>> routeStops;
        public final LongArrayList routeToRun;
        // A depot may run A, B, A. Keep the two A trips separate even when they share a platform.
        private final List<List<Stop>> runs = new ArrayList<>();
        private final java.util.IdentityHashMap<Stop, Integer> runByStop = new java.util.IdentityHashMap<>();

        void beginRun(long routeId) {
            routeToRun.add(routeId);
            runs.add(new ArrayList<>());
        }

        void recordStop(long routeId, Stop stop) {
            runByStop.put(stop, runs.size() - 1);
            runs.getLast().add(stop);
            routeStops.computeIfAbsent(routeId, ignored -> new ArrayList<>()).add(stop);
        }
        public final Siding siding;
        public boolean isFullData;

        public StopsData(Siding siding, boolean isFullData) {
            this.isFullData = isFullData;
            this.allStops = new ObjectArrayList<>();
            this.allStopsNextRoute = new ObjectArrayList<>();
            this.routeToRun = new LongArrayList();
            this.routeStops = new Long2ObjectOpenHashMap<>();
            this.siding = siding;
        }

        public static StopsData constructData(VehicleDataFetchMode dataFetchMode, VehicleExtension vehicle) {
            if(dataFetchMode != VehicleDataFetchMode.SKIP) {
                VehicleDataCache.requestVehicleStopsData(vehicle.getId(), vehicle.vehicleExtraData.getSidingId());
            }

            StopsData fullStopsData = VehicleDataCache.buildVehicleStopsData(vehicle);
            if(dataFetchMode != VehicleDataFetchMode.SKIP && fullStopsData != null) {
                return fullStopsData;
            }

            long sidingId = vehicle.vehicleExtraData.getSidingId();
            Siding siding = MinecraftClientData.getInstance().sidingIdMap.get(sidingId);
            StopsData limitedStopsData = new StopsData(siding, false);
            return buildLimitedStopsData(limitedStopsData, vehicle);
        }

        private static StopsData buildLimitedStopsData(StopsData stopsData, VehicleExtension vehicleExtension) {
            List<SimplifiedRoute> allRoutes = new ArrayList<>();
            SimplifiedRoute lastRoute = MinecraftClientData.getInstance().simplifiedRouteIdMap.get(vehicleExtension.vehicleExtraData.getPreviousRouteId());
            addRouteIfPresent(allRoutes, lastRoute);

            SimplifiedRoute thisRoute = MinecraftClientData.getInstance().simplifiedRouteIdMap.get(vehicleExtension.vehicleExtraData.getThisRouteId());
            addRouteIfPresent(allRoutes, thisRoute);

            SimplifiedRoute nextRoute = MinecraftClientData.getInstance().simplifiedRouteIdMap.get(vehicleExtension.vehicleExtraData.getNextRouteId());
            addRouteIfPresent(allRoutes, nextRoute);

            long lastPlatformId = 0;
            for(SimplifiedRoute route : allRoutes) {
                stopsData.beginRun(route.getId());

                List<SimplifiedRoutePlatform> routePlatforms = route.getPlatforms();
                if (routePlatforms.isEmpty()) {
                    continue;
                }
                Station destinationStation = MinecraftClientData.getInstance().stationIdMap.get(routePlatforms.get(routePlatforms.size()-1).getStationId());

                for(SimplifiedRoutePlatform routePlatform : routePlatforms) {
                    String destinationName = routePlatform.getDestination();
                    Station station = MinecraftClientData.getInstance().stationIdMap.get(routePlatform.getStationId());
                    Platform platform = MinecraftClientData.getInstance().platformIdMap.get(routePlatform.getPlatformId());

                    Stop thisStop = new Stop(route, station, platform, routePlatform.getStationName(), destinationName, "", -1, false);
                    thisStop.destinationStation = destinationStation;
                    // In-station interchange
                    routePlatform.forEach((color, routes) -> {
                        routes.forEach(routeName -> {
                            thisStop.routeInterchanges.add(new Stop.RouteInterchange(color, routeName));
                        });
                    });
                    // Connecting station interchange
                    if(station != null) {
                        station.getInterchangeStationNameToColorToRouteNamesMap(true).forEach((stationName, interchanges) -> {
                            if(!stationName.equals(station.getName())) {
                                interchanges.forEach((color, routeNames) -> {
                                    routeNames.forEach(routeName -> {
                                        thisStop.connectingInterchanges.computeIfAbsent(stationName, k -> new ObjectArrayList<>()).add(new Stop.RouteInterchange(color, routeName));
                                    });
                                });
                            }
                        });
                    }

                    VehicleStopRouteSwitchoverHelper.appendStopWithRouteSwitchover(
                            stopsData.allStops,
                            thisStop,
                            lastPlatformId,
                            routePlatform.getPlatformId(),
                            (prevStop, currentStop) -> {
                                prevStop.roundUpRoute = currentStop;
                                prevStop.reverseAtPlatform = true;
                                prevStop.isRouteSwitchoverStop = true;
                            });
                    stopsData.recordStop(route.getId(), thisStop);
                    lastPlatformId = routePlatform.getPlatformId();
                }
            }
            return stopsData;
        }

        private static void addRouteIfPresent(List<SimplifiedRoute> routes, SimplifiedRoute route) {
            if (route != null && !routes.contains(route)) {
                routes.add(route);
            }
        }
    }

    public static class Stop implements VehicleStopDisplayHelper.StopView, VehicleRouteResolutionHelper.RouteStopView {
        public @ValueNullable SimplifiedRoute route;
        public @ValueNullable Station station;
        public String name;
        public @ValueNullable Platform platform;
        public String destinationName;
        public @ValueNullable String customDestination;
        public List<RouteInterchange> routeInterchanges;
        public Map<String, List<RouteInterchange>> connectingInterchanges;
        public long dwellTimeMillis;
        public double distance;
        public Stop roundUpRoute;
        public boolean isRouteSwitchoverStop;
        @Deprecated
        @ValueNullable
        public Station destinationStation; // Manually obtain the Station of the last stop instead
        @Deprecated
        public long dwellTime; // Use dwellTimeMs instead
        @Deprecated
        public boolean reverseAtPlatform; // Identical to routeSwitchover
        public boolean turnbackPlatform;

        @ApiInternal
        public Stop(SimplifiedRoute route, Station station, Platform platform,
                    String name, String destinationName, String customDestination, double distance, boolean turnbackPlatform) {
            this.route = route;
            this.station = station;
            this.platform = platform;
            this.dwellTime = platform == null ? -1 : platform.getDwellTime() / 500;
            this.dwellTimeMillis = platform == null ? -1 : platform.getDwellTime();
            this.routeInterchanges = new ArrayList<>();
            this.connectingInterchanges = new HashMap<>();
            this.name = name;
            this.destinationName = destinationName;
            this.customDestination = customDestination.isEmpty() ? null : customDestination;
            this.distance = distance;
            this.roundUpRoute = null;
            this.turnbackPlatform = turnbackPlatform;
        }

        @Override
        public long displayPlatformId() {
            return platform == null ? 0 : platform.getId();
        }

        @Override
        public double displayDistance() {
            return distance;
        }

        @Override
        public boolean displayRouteSwitchover() {
            return isRouteSwitchoverStop;
        }

        @Override
        public long routeId() {
            return route == null ? 0 : route.getId();
        }

        public static class RouteInterchange {
            public final int color;
            public final String name;

            @ApiInternal
            public RouteInterchange(int color, String name) {
                this.color = color;
                this.name = name;
            }
        }
    }

    /* Start getters */
    public boolean isRendered() {
        return !renderedCars.isEmpty();
    }
    public boolean isCarRendered(int... cars) {
        for (int car : cars) {
            if (car >= 0 && renderedCars.get(car)) return true;
        }
        return false;
    }
    public boolean isClientPlayerRiding() {
        return VehicleRidingMovement.isRiding(vehicleExtension.getId());
    }
    public VehicleExtension getMtrVehicle() {
        return this.vehicleExtension;
    }
    public long getId() {
        return this.vehicleExtension.getId();
    }
    public @ValueNullable Siding getSiding() {
        return this.stopsData.siding;
    }
    public @ValueNullable String getVehicleId(int carIndex) {
        if(carIndex < 0 || carIndex >= vehicleExtension.vehicleExtraData.immutableVehicleCars.size()) return null;
        return vehicleExtension.vehicleExtraData.immutableVehicleCars.get(carIndex).getVehicleId();
    }
    public double getLength(int carIndex) {
        return vehicleExtension.vehicleExtraData.immutableVehicleCars.get(carIndex).getLength();
    }
    public double getWidth(int carIndex) {
        return vehicleExtension.vehicleExtraData.immutableVehicleCars.get(carIndex).getWidth();
    }
    public TransportMode getTransportMode() {
        return vehicleExtension.getTransportMode();
    }
    public int getCarCount() {
        return vehicleExtension.vehicleExtraData.immutableVehicleCars.size();
    }
    public double getServiceAcceleration() {
        return vehicleExtension.vehicleExtraData.getAcceleration();
    }
    public double getServiceDeceleration() {
        return vehicleExtension.vehicleExtraData.getDeceleration();
    }
    public double getMaxManualSpeed() {
        return vehicleExtension.vehicleExtraData.getMaxManualSpeed();
    }
    public boolean isManualAllowed() {
        return vehicleExtension.vehicleExtraData.getIsManualAllowed();
    }
    public int getManualToAutomaticTime() {
        Siding siding = getSiding();
        return siding == null ? -1 : siding.getManualToAutomaticTime();
    }
    public List<PathData> getPathData() {
        return vehicleExtension.vehicleExtraData.immutablePath;
    }
    public double getRailProgress() {
        return ((VehicleSchemaAccessor) vehicleExtension).getRailProgress();
    }
    public double getRailProgress(int car) {
        double progress = getRailProgress();
        for(int i = 0; i < Math.min(vehicleExtension.vehicleExtraData.immutableVehicleCars.size(), car); i++) {
            progress -= vehicleExtension.vehicleExtraData.immutableVehicleCars.get(i).getLength();
        }
        return progress;
    }
    public int getRailIndex(double railProgress, boolean roundDown) {
        return Utilities.getIndexFromConditionalList(vehicleExtension.vehicleExtraData.immutablePath, railProgress - (roundDown ? 1.0F : 0));
    }
    public double getRailSpeed(int pathIndex) {
        return vehicleExtension.vehicleExtraData.immutablePath.get(pathIndex).getSpeedLimitKilometersPerHour() / 3.6 / 20;
    }
    public int getNotchLevel() {
        return vehicleExtension.vehicleExtraData.getPowerLevel();
    }
    public long getDepartureIndex() {
        return vehicleExtension.getDepartureIndex();
    }
    public double getNotchPosition() {
        return (double)getNotchLevel() / FULL_NOTCH_LEVEL;
    }
    public double getSpeedMs() {
        return vehicleExtension.getSpeed() * 1000;
    }
    public double getSpeedKmh() {
        return getSpeedMs() * 3.6;
    }
    public double getDoorValue() {
        return vehicleExtension.persistentVehicleData.getDoorValue();
    }
    public boolean isCurrentlyManual() {
        return vehicleExtension.vehicleExtraData.getIsCurrentlyManual();
    }
    public boolean isReversed() {
        return vehicleExtension.getReversed();
    }
    public boolean isOnRoute() {
        return vehicleExtension.getIsOnRoute();
    }
    public boolean isDoorOpening() {
        return vehicleExtension.persistentVehicleData.getAdjustedDoorMultiplier(vehicleExtension.vehicleExtraData) > 0;
    }
    public long getTotalDwellTime() {
        int railIndex = getRailIndex(getRailProgress(), true);
        if(railIndex >= 0 && railIndex < vehicleExtension.vehicleExtraData.immutablePath.size()) {
            PathData path = vehicleExtension.vehicleExtraData.immutablePath.get(railIndex);
            if(path != null) {
                return path.getDwellTime();
            }
        }
        return -1;
    }
    /** NOTE: Elapsed Dwell Time is not counted on the client-side, it purely relies on the synced value from the server, which isn't real-time. */
    public long getElapsedDwellTime() {
        return ((VehicleSchemaAccessor) vehicleExtension).getElapsedDwellTime();
    }
}
