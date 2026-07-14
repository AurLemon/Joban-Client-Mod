package com.lx862.jcm.mod.scripting.vehicle;

import com.lx862.jcm.mixin.modded.mtr.VehicleSchemaAccessor;
import com.lx862.jcm.mod.shared.mtr.RouteInterchangeData;
import com.lx862.jcm.mod.shared.vehicle.VehicleRouteResolutionHelper;
import com.lx862.jcm.mod.shared.vehicle.VehicleStopDisplayHelper;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.world.phys.AABB;
import net.minecraft.client.Minecraft;
import org.mtr.client.MinecraftClientData;
import org.mtr.client.VehicleRidingMovement;
import org.mtr.core.data.PathData;
import org.mtr.core.tool.Utilities;
import org.mtr.data.VehicleExtension;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.render.PositionAndRotation;
import org.mtr.render.RenderVehicleHelper;

public final class VehicleRuntimeBridge {
    private static final double LEGACY_STOP_OVERRUN_TOLERANCE = 0.5D;
    private static final Map<Long, VehicleRuntimeState> runtimeStates = new LinkedHashMap<>();

    private VehicleRuntimeBridge() {
    }

    public static void tick() {
        VehicleDataCache.tick();

        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.getConnection() == null) {
            return;
        }

        MinecraftClientData clientData = MinecraftClientData.getInstance();
        Set<Long> activeVehicleIds = new LinkedHashSet<>();

        for (VehicleExtension vehicle : List.copyOf(clientData.vehicles)) {
            activeVehicleIds.add(vehicle.getId());
            VehicleDataCache.FullStopsData stopsData = VehicleDataCache.getOrRequestFullStopsData(vehicle);
            runtimeStates.put(vehicle.getId(), VehicleRuntimeState.from(vehicle, stopsData));
        }

        runtimeStates.keySet().removeIf(vehicleId -> !activeVehicleIds.contains(vehicleId));
    }

    public static void clear() {
        runtimeStates.clear();
    }

    public static VehicleRuntimeState getState(long vehicleId) {
        return runtimeStates.get(vehicleId);
    }

    public static Collection<VehicleRuntimeState> getStates() {
        return List.copyOf(runtimeStates.values());
    }

    public record VehicleRuntimeState(
            long vehicleId,
            long sidingId,
            long thisRouteId,
            long currentPlatformId,
            double railProgress,
            boolean terminating,
            boolean currentlyManual,
            double acceleration,
            double deceleration,
            double maxManualSpeed,
            int powerLevel,
            int carCount,
            double speedMetersPerSecond,
            boolean manualAllowed,
            int manualToAutomaticTime,
            boolean onRoute,
            boolean reversed,
            int routeCount,
            int stopCount,
            boolean fullStopsReady,
            List<VehicleRuntimeStop> stops,
            long departureIndex,
            double doorValue,
            boolean doorOpening,
            long totalDwellTime,
            long elapsedDwellTime,
            boolean clientPlayerRiding,
            int railIndex,
            double railSpeedLimitKmh,
            double railSpeedLimitPerTick,
            String primaryCarVehicleId,
            double firstCarLength,
            double firstCarWidth,
            String transportMode,
            boolean leftDoorOpen,
            boolean rightDoorOpen,
            double firstCarRailProgress,
            double lastCarRailProgress) {
        public VehicleRuntimeState(
                long vehicleId,
                long sidingId,
                long thisRouteId,
                long currentPlatformId,
                double railProgress,
                boolean terminating,
                boolean currentlyManual,
                double acceleration,
                double deceleration,
                double maxManualSpeed,
                int powerLevel,
                int carCount,
                double speedMetersPerSecond,
                boolean onRoute,
                boolean reversed,
                int routeCount,
                int stopCount,
                boolean fullStopsReady,
                List<VehicleRuntimeStop> stops) {
            this(
                    vehicleId,
                    sidingId,
                    thisRouteId,
                    currentPlatformId,
                    railProgress,
                    terminating,
                    currentlyManual,
                    acceleration,
                    deceleration,
                    maxManualSpeed,
                    powerLevel,
                    carCount,
                    speedMetersPerSecond,
                    false,
                    -1,
                    onRoute,
                    reversed,
                    routeCount,
                    stopCount,
                    fullStopsReady,
                    stops,
                    0,
                    0,
                    false,
                    -1,
                    0,
                    false,
                    -1,
                    0,
                    0,
                    "",
                    0,
                    0,
                    "",
                    false,
                    false,
                    0,
                    0);
        }

        public VehicleRuntimeState(
                long vehicleId,
                long sidingId,
                long thisRouteId,
                long currentPlatformId,
                double railProgress,
                boolean terminating,
                boolean currentlyManual,
                double acceleration,
                double deceleration,
                double maxManualSpeed,
                int powerLevel,
                int carCount,
                double speedMetersPerSecond,
                boolean manualAllowed,
                int manualToAutomaticTime,
                boolean onRoute,
                boolean reversed,
                int routeCount,
                int stopCount,
                boolean fullStopsReady,
                List<VehicleRuntimeStop> stops) {
            this(
                    vehicleId,
                    sidingId,
                    thisRouteId,
                    currentPlatformId,
                    railProgress,
                    terminating,
                    currentlyManual,
                    acceleration,
                    deceleration,
                    maxManualSpeed,
                    powerLevel,
                    carCount,
                    speedMetersPerSecond,
                    manualAllowed,
                    manualToAutomaticTime,
                    onRoute,
                    reversed,
                    routeCount,
                    stopCount,
                    fullStopsReady,
                    stops,
                    0,
                    0,
                    false,
                    -1,
                    0,
                    false,
                    -1,
                    0,
                    0,
                    "",
                    0,
                    0,
                    "",
                    false,
                    false,
                    0,
                    0);
        }

        public VehicleRuntimeState(
                long vehicleId,
                long sidingId,
                long thisRouteId,
                long currentPlatformId,
                double railProgress,
                boolean terminating,
                boolean currentlyManual,
                double acceleration,
                double deceleration,
                double maxManualSpeed,
                int powerLevel,
                int carCount,
                double speedMetersPerSecond,
                boolean manualAllowed,
                int manualToAutomaticTime,
                boolean onRoute,
                boolean reversed,
                int routeCount,
                int stopCount,
                boolean fullStopsReady,
                List<VehicleRuntimeStop> stops,
                long departureIndex,
                double doorValue,
                boolean doorOpening,
                long totalDwellTime,
                long elapsedDwellTime,
                boolean clientPlayerRiding,
                int railIndex,
                double railSpeedLimitKmh,
                double railSpeedLimitPerTick) {
            this(
                    vehicleId,
                    sidingId,
                    thisRouteId,
                    currentPlatformId,
                    railProgress,
                    terminating,
                    currentlyManual,
                    acceleration,
                    deceleration,
                    maxManualSpeed,
                    powerLevel,
                    carCount,
                    speedMetersPerSecond,
                    manualAllowed,
                    manualToAutomaticTime,
                    onRoute,
                    reversed,
                    routeCount,
                    stopCount,
                    fullStopsReady,
                    stops,
                    departureIndex,
                    doorValue,
                    doorOpening,
                    totalDwellTime,
                    elapsedDwellTime,
                    clientPlayerRiding,
                    railIndex,
                    railSpeedLimitKmh,
                    railSpeedLimitPerTick,
                    "",
                    0,
                    0,
                    "",
                    false,
                    false,
                    0,
                    0);
        }

        public static VehicleRuntimeState from(VehicleExtension vehicle, VehicleDataCache.FullStopsData stopsData) {
            VehicleRuntimeStopSnapshotBuilder.StopSnapshot stopSnapshot = buildStopSnapshot(stopsData);
            double railProgress = ((VehicleSchemaAccessor) vehicle).getRailProgress();
            long resolvedRouteId = resolveCurrentRouteId(
                    vehicle.vehicleExtraData.getThisRouteId(),
                    vehicle.vehicleExtraData.getThisPlatformId(),
                    stopSnapshot,
                    railProgress);
            int manualToAutomaticTime = stopsData != null && stopsData.siding != null ? stopsData.siding.getManualToAutomaticTime() : -1;
            long departureIndex = vehicle.getDepartureIndex();
            double doorValue = vehicle.persistentVehicleData.getDoorValue();
            boolean doorOpening = vehicle.persistentVehicleData.getAdjustedDoorMultiplier(vehicle.vehicleExtraData) > 0;
            long totalDwellTime = resolveTotalDwellTime(vehicle, railProgress);
            long elapsedDwellTime = invokeVehicleLong(vehicle, "getElapsedDwellTime");
            boolean clientPlayerRiding = VehicleRidingMovement.isRiding(vehicle.getId());
            int railIndex = resolveRailIndex(vehicle, railProgress);
            double railSpeedLimitKmh = resolveRailSpeedLimitKmh(vehicle, railIndex);
            double railSpeedLimitPerTick = resolveRailSpeedLimitPerTick(vehicle, railIndex);
            String primaryCarVehicleId = vehicle.vehicleExtraData.immutableVehicleCars.isEmpty()
                    ? ""
                    : vehicle.vehicleExtraData.immutableVehicleCars.get(0).getVehicleId();
            double firstCarLength = vehicle.vehicleExtraData.immutableVehicleCars.isEmpty()
                    ? 0
                    : vehicle.vehicleExtraData.immutableVehicleCars.get(0).getLength();
            double firstCarWidth = vehicle.vehicleExtraData.immutableVehicleCars.isEmpty()
                    ? 0
                    : vehicle.vehicleExtraData.immutableVehicleCars.get(0).getWidth();
            String transportMode = vehicle.getTransportMode() == null ? "" : vehicle.getTransportMode().name();
            DoorSummary doorSummary = resolveDoorSummary(vehicle);
            double firstCarRailProgress = resolveCarRailProgress(vehicle, 0, railProgress);
            double lastCarRailProgress = resolveCarRailProgress(
                    vehicle,
                    Math.max(0, vehicle.vehicleExtraData.immutableVehicleCars.size() - 1),
                    railProgress);

            return new VehicleRuntimeState(
                    vehicle.getId(),
                    vehicle.vehicleExtraData.getSidingId(),
                    resolvedRouteId,
                    vehicle.vehicleExtraData.getThisPlatformId(),
                    railProgress,
                    vehicle.vehicleExtraData.getIsTerminating(),
                    vehicle.vehicleExtraData.getIsCurrentlyManual(),
                    vehicle.vehicleExtraData.getAcceleration(),
                    vehicle.vehicleExtraData.getDeceleration(),
                    vehicle.vehicleExtraData.getMaxManualSpeed(),
                    vehicle.vehicleExtraData.getPowerLevel(),
                    vehicle.vehicleExtraData.immutableVehicleCars.size(),
                    vehicle.getSpeed() * 1000,
                    vehicle.vehicleExtraData.getIsManualAllowed(),
                    manualToAutomaticTime,
                    vehicle.getIsOnRoute(),
                    vehicle.getReversed(),
                    stopSnapshot.routeCount(),
                    stopSnapshot.stopCount(),
                    stopSnapshot.fullStopsReady(),
                    stopSnapshot.stops(),
                    departureIndex,
                    doorValue,
                    doorOpening,
                    totalDwellTime,
                    elapsedDwellTime,
                    clientPlayerRiding,
                    railIndex,
                    railSpeedLimitKmh,
                    railSpeedLimitPerTick,
                    primaryCarVehicleId,
                    firstCarLength,
                    firstCarWidth,
                    transportMode,
                    doorSummary.leftDoorOpen(),
                    doorSummary.rightDoorOpen(),
                    firstCarRailProgress,
                    lastCarRailProgress);
        }

        private static DoorSummary resolveDoorSummary(VehicleExtension vehicle) {
            if (vehicle.persistentVehicleData.getDoorValue() <= 0 || vehicle.vehicleExtraData.immutableVehicleCars.isEmpty()) {
                return DoorSummary.CLOSED;
            }

            ObjectArrayList<PositionAndRotation> positions = vehicle.getSmoothedVehicleCarsAndPositions(0).stream()
                    .map(vehicleCarAndPosition -> {
                        ObjectArrayList<PositionAndRotation> bogiePositions = new ObjectArrayList<>();
                        vehicleCarAndPosition.right().forEach(bogiePosition -> bogiePositions.add(new PositionAndRotation(
                                bogiePosition.positionAndTiltAngle1().position(),
                                bogiePosition.positionAndTiltAngle2().position(),
                                bogiePosition.positionAndTiltAngle1().tiltAngle(),
                                bogiePosition.positionAndTiltAngle2().tiltAngle(),
                                true)));
                        return new PositionAndRotation(
                                bogiePositions,
                                vehicleCarAndPosition.left(),
                                vehicle.getTransportMode().hasPitchAscending || vehicle.getTransportMode().hasPitchDescending);
                    })
                    .collect(java.util.stream.Collectors.toCollection(ObjectArrayList::new));

            boolean leftDoorOpen = false;
            boolean rightDoorOpen = false;
            int carCount = Math.min(vehicle.vehicleExtraData.immutableVehicleCars.size(), positions.size());
            for (int i = 0; i < carCount; i++) {
                PositionAndRotation posAndRotation = positions.get(i);
                double halfWidth = vehicle.vehicleExtraData.immutableVehicleCars.get(i).getWidth() / 2;
                double halfLength = vehicle.vehicleExtraData.immutableVehicleCars.get(i).getLength() / 2;

                leftDoorOpen |= RenderVehicleHelper.canOpenDoors(
                        new AABB(-halfWidth - 0.1, -1, -halfLength, -halfWidth, 1, halfLength),
                        posAndRotation,
                        ignored -> {});
                rightDoorOpen |= RenderVehicleHelper.canOpenDoors(
                        new AABB(halfWidth, -1, -halfLength, halfWidth + 0.1, 1, halfLength),
                        posAndRotation,
                        ignored -> {});

                if (leftDoorOpen && rightDoorOpen) {
                    break;
                }
            }

            return new DoorSummary(leftDoorOpen, rightDoorOpen);
        }

        private static double resolveCarRailProgress(VehicleExtension vehicle, int carIndex, double railProgress) {
            if (carIndex < 0 || vehicle.vehicleExtraData.immutableVehicleCars.isEmpty()) {
                return railProgress;
            }

            double carRailProgress = railProgress;
            int cappedCarIndex = Math.min(carIndex, vehicle.vehicleExtraData.immutableVehicleCars.size() - 1);
            for (int i = 0; i < cappedCarIndex; i++) {
                carRailProgress -= vehicle.vehicleExtraData.immutableVehicleCars.get(i).getLength();
            }
            return carRailProgress;
        }

        private record DoorSummary(boolean leftDoorOpen, boolean rightDoorOpen) {
            private static final DoorSummary CLOSED = new DoorSummary(false, false);
        }

        static long resolveCurrentRouteId(
                long fallbackRouteId,
                long currentPlatformId,
                VehicleRuntimeStopSnapshotBuilder.StopSnapshot stopSnapshot,
                double railProgress) {
            if (stopSnapshot == null) {
                return fallbackRouteId;
            }
            return VehicleRouteResolutionHelper.resolveCurrentRouteId(
                    fallbackRouteId,
                    stopSnapshot.stops(),
                    stopSnapshot.fullStopsReady(),
                    currentPlatformId,
                    railProgress);
        }

        public static VehicleRuntimeStop selectDisplayStop(
                List<VehicleRuntimeStop> stops,
                boolean fullStopsReady,
                long currentPlatformId,
                double railProgress) {
            if (stops.isEmpty()) {
                return null;
            }

            boolean limitedFallback = !fullStopsReady;
            boolean distanceAvailable = stops.get(0).distance() >= 0;

            int nextStopIndex = findNextStopIndex(stops, railProgress, currentPlatformId);
            VehicleRuntimeStop nextDisplayStop = findNextNonSwitchoverStop(stops, nextStopIndex);
            if (nextDisplayStop != null) {
                return nextDisplayStop;
            }

            VehicleRuntimeStop effectiveCurrentPlatformStop =
                    findEffectiveCurrentPlatformStop(stops, currentPlatformId, railProgress);
            if (effectiveCurrentPlatformStop != null) {
                return effectiveCurrentPlatformStop;
            }

            if (limitedFallback && !distanceAvailable) {
                VehicleRuntimeStop firstDisplayStop = findFirstNonSwitchoverStop(stops);
                if (firstDisplayStop != null && stops.get(0).routeSwitchover()) {
                    return firstDisplayStop;
                }
                return null;
            }

            VehicleRuntimeStop lastDisplayStop = findLastNonSwitchoverStop(stops);
            if (lastDisplayStop != null) {
                return lastDisplayStop;
            }

            for (VehicleRuntimeStop stop : stops) {
                return stop;
            }
            return null;
        }

        public static VehicleRuntimeStop findNextNonSwitchoverStop(List<VehicleRuntimeStop> stops, int startIndex) {
            if (startIndex < 0 || startIndex >= stops.size()) {
                return null;
            }

            for (int i = startIndex; i < stops.size(); i++) {
                VehicleRuntimeStop stop = stops.get(i);
                if (!stop.routeSwitchover()) {
                    return stop;
                }
            }

            return null;
        }

        public static VehicleRuntimeStop findFirstNonSwitchoverStop(List<VehicleRuntimeStop> stops) {
            return findNextNonSwitchoverStop(stops, 0);
        }

        public static VehicleRuntimeStop findLastNonSwitchoverStop(List<VehicleRuntimeStop> stops) {
            for (int i = stops.size() - 1; i >= 0; i--) {
                VehicleRuntimeStop stop = stops.get(i);
                if (!stop.routeSwitchover()) {
                    return stop;
                }
            }

            return null;
        }

        public boolean hasStrictEffectiveCurrentPlatform() {
            return isCurrentPlatformStrictlyEffective(stops, currentPlatformId, railProgress);
        }

        public static boolean isCurrentPlatformStrictlyEffective(
                List<VehicleRuntimeStop> stops,
                long currentPlatformId,
                double railProgress) {
            return findEffectiveCurrentPlatformStop(stops, currentPlatformId, railProgress) != null;
        }

        public boolean hasSelectorCurrentPlatformMatch() {
            return hasSelectorCurrentPlatformMatch(stops, currentPlatformId, railProgress);
        }

        public static boolean hasSelectorCurrentPlatformMatch(
                List<VehicleRuntimeStop> stops,
                long currentPlatformId,
                double railProgress) {
            return VehicleStopDisplayHelper.hasSelectorCurrentPlatformMatch(stops, currentPlatformId, railProgress);
        }

        public static int findNextStopIndex(
                List<VehicleRuntimeStop> stops,
                double railProgress,
                long currentPlatformId) {
            boolean distanceAvailable = !stops.isEmpty() && stops.get(0).distance() >= 0;

            if (distanceAvailable) {
                return VehicleStopDisplayHelper.findNextDisplayStopIndex(
                        stops,
                        railProgress,
                        currentPlatformId,
                        LEGACY_STOP_OVERRUN_TOLERANCE);
            }

            if (currentPlatformId != 0) {
                for (int i = 0; i < stops.size(); i++) {
                    VehicleRuntimeStop stop = stops.get(i);
                    if (stop.platformId() == currentPlatformId) {
                        return i;
                    }
                }
            }

            return -1;
        }

        public static VehicleRuntimeStop findEffectiveCurrentPlatformStop(
                List<VehicleRuntimeStop> stops,
                long currentPlatformId,
                double railProgress) {
            if (currentPlatformId == 0) {
                return null;
            }

            VehicleRuntimeStop bestStop = null;
            double bestRemainingDistance = Double.POSITIVE_INFINITY;
            for (VehicleRuntimeStop stop : stops) {
                if (stop.routeSwitchover() || stop.platformId() != currentPlatformId) {
                    continue;
                }

                if (stop.distance() < 0) {
                    if (bestStop == null) {
                        bestStop = stop;
                    }
                    continue;
                }

                double remainingDistance = stop.distance() - railProgress;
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

        static VehicleRuntimeStopSnapshotBuilder.StopSnapshot buildStopSnapshot(VehicleDataCache.FullStopsData stopsData) {
            if (stopsData == null) {
                return VehicleRuntimeStopSnapshotBuilder.build(0, List.of(), false);
            }

            List<VehicleRuntimeStopSnapshotBuilder.SourceStop> sourceStops = new ArrayList<>(stopsData.allStops.size());
            for (VehicleDataCache.FullStop stop : stopsData.allStops) {
                sourceStops.add(new VehicleRuntimeStopSnapshotBuilder.SourceStop(
                        stop.route == null ? 0 : stop.route.getId(),
                        stop.station == null ? 0 : stop.station.getId(),
                        stop.platform == null ? 0 : stop.platform.getId(),
                        stop.stationName,
                        stop.destination,
                        stop.customDestination,
                        stop.destinationStation == null ? "" : stop.destinationStation.getName(),
                        stop.distance,
                        stop.turnbackPlatform,
                        stop.isRouteSwitchoverStop,
                        stop.reverseAtPlatform,
                        stop.roundUpRoute == null || stop.roundUpRoute.route == null ? 0 : stop.roundUpRoute.route.getId(),
                        stop.roundUpRoute == null || stop.roundUpRoute.platform == null ? 0 : stop.roundUpRoute.platform.getId(),
                        stop.roundUpRoute == null ? "" : stop.roundUpRoute.stationName,
                        List.copyOf(stop.routeInterchanges),
                        copyConnectingInterchanges(stop.connectingInterchanges)));
            }

            return VehicleRuntimeStopSnapshotBuilder.build(stopsData.routeToRun.size(), sourceStops, stopsData.isFullData);
        }

        private static Map<String, List<RouteInterchangeData>> copyConnectingInterchanges(
                Map<String, List<RouteInterchangeData>> connectingInterchanges) {
            Map<String, List<RouteInterchangeData>> copied = new HashMap<>();
            connectingInterchanges.forEach((stationName, interchanges) -> copied.put(stationName, List.copyOf(interchanges)));
            return Map.copyOf(copied);
        }

        private static long resolveTotalDwellTime(VehicleExtension vehicle, double railProgress) {
            int railIndex = Utilities.getIndexFromConditionalList(vehicle.vehicleExtraData.immutablePath, railProgress - 1.0F);
            List<PathData> path = vehicle.vehicleExtraData.immutablePath;
            if (railIndex < 0 || railIndex >= path.size()) {
                return -1;
            }

            PathData currentPath = path.get(railIndex);
            return currentPath == null ? -1 : currentPath.getDwellTime();
        }

        private static long invokeVehicleLong(VehicleExtension vehicle, String methodName) {
            try {
                Object value = vehicle.getClass().getMethod(methodName).invoke(vehicle);
                if (value instanceof Number number) {
                    return number.longValue();
                }
            } catch (ReflectiveOperationException ignored) {
            }
            return 0;
        }

        private static int resolveRailIndex(VehicleExtension vehicle, double railProgress) {
            return Utilities.getIndexFromConditionalList(vehicle.vehicleExtraData.immutablePath, railProgress - 1.0F);
        }

        private static double resolveRailSpeedLimitKmh(VehicleExtension vehicle, int railIndex) {
            List<PathData> path = vehicle.vehicleExtraData.immutablePath;
            if (railIndex < 0 || railIndex >= path.size()) {
                return 0;
            }

            PathData currentPath = path.get(railIndex);
            return currentPath == null ? 0 : currentPath.getSpeedLimitKilometersPerHour();
        }

        private static double resolveRailSpeedLimitPerTick(VehicleExtension vehicle, int railIndex) {
            return resolveRailSpeedLimitKmh(vehicle, railIndex) / 3.6D / 20D;
        }
    }

    public record VehicleRuntimeStop(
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
            List<RouteInterchangeData> routeInterchanges,
            Map<String, List<RouteInterchangeData>> connectingInterchanges) implements VehicleStopDisplayHelper.StopView, VehicleRouteResolutionHelper.RouteStopView {
        public VehicleRuntimeStop(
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
                    Map.of());
        }

        @Override
        public long displayPlatformId() {
            return platformId;
        }

        @Override
        public double displayDistance() {
            return distance;
        }

        @Override
        public boolean displayRouteSwitchover() {
            return routeSwitchover;
        }

        public int connectingInterchangeCount() {
            int total = 0;
            for (List<RouteInterchangeData> interchanges : connectingInterchanges.values()) {
                total += interchanges.size();
            }
            return total;
        }
    }
}
