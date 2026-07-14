package com.lx862.mtrscripting.mod.impl.mtr.vehicle;

import com.lx862.jcm.mod.shared.mtr.RouteInterchangeData;
import com.lx862.jcm.mod.shared.mtr.RouteStopsData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;
import com.lx862.mtrscripting.mod.impl.mtr.MTRDatasetHolder;
import org.mtr.core.data.*;
import org.mtr.client.MinecraftClientData;
import org.mtr.data.VehicleExtension;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.client.Minecraft;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

/**
 * A custom place to store MTR data requested by scripts
 * Required as {@link MinecraftClientData} will strip out non-nearby data.
 */
public class VehicleDataCache {
    public static final MTRDatasetHolder mtrData = new MTRDatasetHolder();
    private static final VehicleStopsRequestTracker vehicleStopsCache = new VehicleStopsRequestTracker();

    /* Data transfer counter to diagnose network usage in Debug Overlay */
    public static long stopsDataByteCounter;
    public static long mtrDataByteCounter;

    /**
     * Sends a Minecraft packet to request the full stops data from the specified vehicle.
     * Packet only sent on first invocation of the vehicleId
     * @param vehicleId The numeric id of the vehicle
     * @param sidingId The numeric siding id of the belonging vehicle
     */
    public static void requestVehicleStopsData(long vehicleId, long sidingId) {
        if (!vehicleStopsCache.shouldRequest(vehicleId, sidingId)) {
            return;
        }

        vehicleStopsCache.markPending(vehicleId, sidingId);
        sendStopsDataRequest(vehicleId, sidingId);
    }

    private static void sendStopsDataRequest(long vehicleId, long sidingId) {
        try {
            Class<?> payloadClass = Class.forName("com.lx862.jcm.mod.networking.payload.RequestStopsDataPayload");
            Constructor<?> payloadConstructor = payloadClass.getConstructor(long.class, long.class);
            Object payload = payloadConstructor.newInstance(vehicleId, sidingId);

            Class<?> networkingClass = Class.forName("com.lx862.jcm.mod.networking.NeoForgeNetworking");
            Method sendToServerMethod = networkingClass.getMethod("sendToServer", CustomPacketPayload.class);
            sendToServerMethod.invoke(null, payload);
        } catch (ReflectiveOperationException ignored) {
            // The isolated main source-set compile excludes the old networking package.
            // At runtime this method is only useful when that bridge is present.
        }
    }

    public static VehicleWrapper.StopsData buildVehicleStopsData(VehicleExtension vehicleExtension) {
        SimplifiedStopsData simplifiedStopsData = vehicleStopsCache.get(vehicleExtension.getId());
        if(simplifiedStopsData == null) return null;

        Siding siding = VehicleDataCache.mtrData.sidingIdMap.get(vehicleExtension.vehicleExtraData.getSidingId());
        VehicleStopsReadiness readiness = new VehicleStopsReadiness(siding != null);
        VehicleWrapper.StopsData stopsData = new VehicleWrapper.StopsData(siding, true);

        long lastPlatformId = 0;
        for(RouteStopsData routeStopsData : simplifiedStopsData.routeStopsData) {
            long routeId = routeStopsData.routeId;
            SimplifiedRoute route = VehicleDataCache.mtrData.routeIdMap.get(routeId);
            readiness.require(route != null);
            stopsData.routeToRun.add(routeId);

            if (routeStopsData.stops.isEmpty()) {
                continue;
            }

            SimplifiedStopData lastStop = routeStopsData.stops.get(routeStopsData.stops.size() - 1);
            Station destinationStation = VehicleDataCache.mtrData.stationIdMap.get(lastStop.stationId);
            readiness.require(lastStop.stationId == 0 || destinationStation != null);

            int stopIdx = 0;
            for(SimplifiedStopData simplifiedStop : routeStopsData.stops) {
                Station station = VehicleDataCache.mtrData.stationIdMap.get(simplifiedStop.stationId);
                Platform platform = VehicleDataCache.mtrData.platformIdMap.get(simplifiedStop.platformId);
                readiness.require(simplifiedStop.stationId == 0 || station != null);
                readiness.require(simplifiedStop.platformId == 0 || platform != null);
                String stationName = station == null ? platform == null ? "" : platform.getName() : station.getName();

                VehicleWrapper.Stop thisStop = new VehicleWrapper.Stop(route, station, platform, stationName, simplifiedStop.destination, simplifiedStop.customDestination, simplifiedStop.distance, simplifiedStop.turnbackPlatform);
                thisStop.destinationStation = destinationStation;

                if(route != null) {
                    List<SimplifiedRoutePlatform> platforms = route.getPlatforms();
                    if(stopIdx < platforms.size()) {
                        SimplifiedRoutePlatform simplifiedRoutePlatform = platforms.get(stopIdx);
                        simplifiedRoutePlatform.forEach((color, name) -> {
                            name.forEach(routeName -> {
                                thisStop.routeInterchanges.add(new VehicleWrapper.Stop.RouteInterchange(color, routeName));
                            });
                        });
                    }
                }
                if(station != null) {
                    mtrData.connectingStationInterchangeMap.getOrDefault(station.getId(), new HashMap<>()).forEach((connectingStationName, interchanges) -> {
                        List<VehicleWrapper.Stop.RouteInterchange> converted = new ArrayList<>();
                        for (RouteInterchangeData interchange : interchanges) {
                            converted.add(new VehicleWrapper.Stop.RouteInterchange(interchange.color(), interchange.name()));
                        }
                        thisStop.connectingInterchanges.put(connectingStationName, converted);
                    });
                }

                VehicleStopRouteSwitchoverHelper.appendStopWithRouteSwitchover(
                        stopsData.allStops,
                        thisStop,
                        lastPlatformId,
                        simplifiedStop.platformId,
                        (prevStop, currentStop) -> {
                            prevStop.roundUpRoute = currentStop;
                            prevStop.reverseAtPlatform = true;
                            prevStop.isRouteSwitchoverStop = true;
                        });
                stopsData.routeStops.computeIfAbsent(routeId, (k) -> new ArrayList<>()).add(thisStop);
                lastPlatformId = simplifiedStop.platformId;
                stopIdx++;
            }
        }

        stopsData.isFullData = readiness.isReady();
        return stopsData;
    }

    private static final class VehicleStopsReadiness {
        private boolean ready;

        private VehicleStopsReadiness(boolean ready) {
            this.ready = ready;
        }

        private void require(boolean condition) {
            ready &= condition;
        }

        private boolean isReady() {
            return ready;
        }
    }

    public static void clearData() {
        stopsDataByteCounter = 0;
        mtrDataByteCounter = 0;
        vehicleStopsCache.clearAll();
        mtrData.stations.clear();
        mtrData.platforms.clear();
        mtrData.routes.clear();
        mtrData.sidings.clear();
        mtrData.stationIdMap.clear();
        mtrData.platformIdMap.clear();
        mtrData.routeIdMap.clear();
        mtrData.sidingIdMap.clear();
    }

    public static void putStopsDataCache(long vehicleId, SimplifiedStopsData stopsData) {
        vehicleStopsCache.put(vehicleId, 0, stopsData);
    }

    public static void putStopsDataCache(long vehicleId, long sidingId, SimplifiedStopsData stopsData) {
        vehicleStopsCache.put(vehicleId, sidingId, stopsData);
    }

    public static void clearStopsDataCache(long vehicleId) {
        vehicleStopsCache.clear(vehicleId);
    }

    public static void putMTRDataCache(MTRDatasetHolder other) {
        mtrData.addFrom(other);
    }

    public static void tick() {
        boolean needRegenerateCache = false;
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.level == null || minecraft.player == null || minecraft.getConnection() == null) {
            return;
        }

        MinecraftClientData clientData = MinecraftClientData.getInstance();

        for(int i = 0; i < mtrData.stations.size(); i++) {
            Station data = mtrData.stations.get(i);
            Station mtrData = clientData.stationIdMap.get(data.getId());
            if(mtrData != null && !mtrData.equals(data)) {
                VehicleDataCache.mtrData.stations.set(i, mtrData);
                needRegenerateCache = true;
            }
        }
        for(int i = 0; i < mtrData.routes.size(); i++) {
            SimplifiedRoute data = mtrData.routes.get(i);
            SimplifiedRoute mtrData = clientData.simplifiedRouteIdMap.get(data.getId());
            if(mtrData != null && !mtrData.equals(data)) {
                VehicleDataCache.mtrData.routes.set(i, mtrData);
                needRegenerateCache = true;
            }
        }
        for(int i = 0; i < mtrData.platforms.size(); i++) {
            Platform data = mtrData.platforms.get(i);
            Platform mtrData = clientData.platformIdMap.get(data.getId());
            if(mtrData != null && !mtrData.equals(data)) {
                VehicleDataCache.mtrData.platforms.set(i, mtrData);
                needRegenerateCache = true;
            }
        }
        for(int i = 0; i < mtrData.sidings.size(); i++) {
            Siding data = mtrData.sidings.get(i);
            Siding mtrData = clientData.sidingIdMap.get(data.getId());
            if(mtrData != null && !mtrData.equals(data)) {
                VehicleDataCache.mtrData.sidings.set(i, mtrData);
                needRegenerateCache = true;
            }
        }
        if(needRegenerateCache) {
            mtrData.generateIdMapCache();
        }
    }

}
