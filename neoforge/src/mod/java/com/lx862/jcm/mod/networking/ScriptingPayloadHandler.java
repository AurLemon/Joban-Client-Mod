package com.lx862.jcm.mod.networking;

import com.lx862.jcm.mixin.modded.mtr.MTRMainAccessor;
import com.lx862.jcm.mixin.modded.tsc.MainAccessorMixin;
import com.lx862.jcm.mod.networking.payload.MtrDataPayload;
import com.lx862.jcm.mod.networking.payload.RequestMtrDataPayload;
import com.lx862.jcm.mod.networking.payload.RequestStopsDataPayload;
import com.lx862.jcm.mod.networking.payload.StopsDataRouteSwitchoverMarker;
import com.lx862.jcm.mod.networking.payload.StopsDataPayload;
import com.lx862.jcm.mod.scripting.MTRDatasetHolder;
import com.lx862.jcm.mod.shared.mtr.RouteStopsData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;
import com.lx862.jcm.mod.scripting.vehicle.VehicleDataCache;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.mtr.MTR;
import org.mtr.core.Main;
import org.mtr.core.data.Depot;
import org.mtr.core.data.PathData;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Route;
import org.mtr.core.data.RoutePlatformData;
import org.mtr.core.data.Siding;
import org.mtr.core.data.SimplifiedRoute;
import org.mtr.core.data.Vehicle;
import org.mtr.core.simulation.Simulator;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArraySet;

public final class ScriptingPayloadHandler {
    private ScriptingPayloadHandler() {
    }

    public static void handleRequestStopsData(RequestStopsDataPayload payload, IPayloadContext context) {
        if (com.lx862.jcm.mod.config.JCMServerConfig.disabled(true)) return;
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }

        context.enqueueWork(() -> {
            var level = player.serverLevel();
            Simulator simulator = findSimulator(level);
            if (simulator == null) {
                return;
            }

            simulator.run(() -> {
                SimplifiedStopsData data = buildStopsData(simulator, payload.vehicleId(), payload.sidingId());
                if (data != null) {
                    var response = StopsDataPayload.from(payload.vehicleId(), payload.sidingId(), data);
                    player.server.execute(() -> {
                        if (!player.isRemoved() && player.level() == level) PacketDistributor.sendToPlayer(player, response);
                    });
                }
            });
        });
    }

    public static void handleStopsData(StopsDataPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            SimplifiedStopsData data = payload.toSimplifiedStopsData();
            VehicleDataCache.putStopsDataCache(payload.vehicleId(), payload.sidingId(), data);
            com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache.putStopsDataCache(
                    payload.vehicleId(),
                    payload.sidingId(),
                    data);
            VehicleDataCache.requestMissingMtrData(data, payload.sidingId());
        });
    }

    public static void handleRequestMtrData(RequestMtrDataPayload payload, IPayloadContext context) {
        if (com.lx862.jcm.mod.config.JCMServerConfig.disabled(false)) return;
        if (!(context.player() instanceof ServerPlayer player)) {
            return;
        }

        context.enqueueWork(() -> {
            var level = player.serverLevel();
            Simulator simulator = findSimulator(level);
            if (simulator == null) {
                return;
            }

            simulator.run(() -> {
                MTRDatasetHolder data = new MTRDatasetHolder();
                for (long stationId : payload.stationIds()) {
                    data.addStation(simulator.stationIdMap.get(stationId));
                }
                for (long sidingId : payload.sidingIds()) {
                    data.addSiding(simulator.sidingIdMap.get(sidingId));
                }
                for (long routeId : payload.routeIds()) {
                    ObjectArrayList<SimplifiedRoute> routes = new ObjectArrayList<>();
                    Route route = simulator.routeIdMap.get(routeId);
                    if (route == null) continue;
                    SimplifiedRoute.addToList(routes, route);
                    if (!routes.isEmpty()) {
                        data.addRoute(routes.get(0));
                    }
                }
                for (long platformId : payload.platformIds()) {
                    data.addPlatform(simulator.platformIdMap.get(platformId));
                }

                // Serialize while still on the simulator thread, before handing off the immutable payload.
                var responses = MtrDataPayload.batches(data);
                player.server.execute(() -> {
                    if (!player.isRemoved() && player.level() == level) {
                        responses.forEach(response -> PacketDistributor.sendToPlayer(player, response));
                    }
                });
            });
        });
    }

    public static void handleMtrData(MtrDataPayload payload, IPayloadContext context) {
        context.enqueueWork(() -> {
            VehicleDataCache.putMTRDataCache(payload.toDatasetHolder());
            com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache.putMTRDataCache(
                    new com.lx862.mtrscripting.mod.impl.mtr.MTRDatasetHolder(payload.json()));
        });
    }

    private static Simulator findSimulator(Level level) {
        Main main = MTRMainAccessor.getMain();
        if (main == null) {
            return null;
        }

        String worldId = MTR.getWorldId(level);
        for (Simulator simulator : ((MainAccessorMixin) main).getSimulators()) {
            if (simulator.dimension.equals(worldId)) {
                return simulator;
            }
        }
        return null;
    }

    private static SimplifiedStopsData buildStopsData(Simulator simulator, long vehicleId, long sidingId) {
        Siding siding = simulator.sidingIdMap.get(sidingId);
        if (siding == null) {
            return null;
        }

        Depot depot = siding.area;
        if (depot == null) {
            return null;
        }

        Vehicle vehicle = findVehicle(siding, vehicleId);
        if (vehicle == null) {
            return null;
        }

        SimplifiedStopsData simplifiedStopsData = new SimplifiedStopsData();
        if (depot.routes.isEmpty()) {
            return simplifiedStopsData;
        }

        int routeIndex = 0;
        Route currentRoute = depot.routes.get(routeIndex);
        RouteStopsData routeStopsData = new RouteStopsData(currentRoute.getId());
        List<PathData> vehiclePath = vehicle.vehicleExtraData.immutablePath;

        for (int i = 0; i < vehiclePath.size(); i++) {
            PathData currentPath = vehiclePath.get(i);
            if (!currentPath.getRail().isPlatform() || currentPath.getDwellTime() <= 0) {
                continue;
            }

            ObjectArrayList<RoutePlatformData> routePlatforms = currentRoute.getRoutePlatforms();
            int routePlatformIndex = routeStopsData.stops.size();
            if (routePlatformIndex >= routePlatforms.size()) {
                continue;
            }

            boolean finalRouteStop = routePlatformIndex == routePlatforms.size() - 1;
            RoutePlatformData routePlatformData = routePlatforms.get(routePlatformIndex);
            Platform platform = routePlatformData.getPlatform();
            if (platform == null) return null;
            long platformId = platform.getId();
            double distance = currentPath.getEndDistance();
            boolean turnbackPlatform = i + 1 < vehiclePath.size() && vehiclePath.get(i + 1).isOppositeRail(currentPath);

            SimplifiedStopData stop = ScriptingStopsBuilderSupport.createStop(
                    currentRoute,
                    routePlatformData,
                    routePlatformIndex,
                    distance,
                    turnbackPlatform);
            routeStopsData.addStop(stop);

            if (finalRouteStop) {
                simplifiedStopsData.addRouteStopsData(routeStopsData);
                routeIndex++;
                if (routeIndex >= depot.routes.size()) {
                    break;
                }

                currentRoute = depot.routes.get(routeIndex);
                routeStopsData = new RouteStopsData(currentRoute.getId());
                if (!currentRoute.getRoutePlatforms().isEmpty()
                        && currentRoute.getRoutePlatforms().get(0).getPlatform() != null
                        && currentRoute.getRoutePlatforms().get(0).getPlatform().getId() == platformId) {
                    RoutePlatformData nextRouteFirstPlatform = currentRoute.getRoutePlatforms().get(0);
                    routeStopsData.addStop(ScriptingStopsBuilderSupport.createStop(
                            currentRoute,
                            nextRouteFirstPlatform,
                            0,
                            distance,
                            turnbackPlatform));
                }
            }
        }

        StopsDataRouteSwitchoverMarker.mark(simplifiedStopsData);

        return simplifiedStopsData;
    }

    private static Vehicle findVehicle(Siding siding, long vehicleId) {
        ObjectArraySet<Vehicle> vehicles = new ObjectArraySet<>();
        siding.iterateVehicles(vehicles::add);
        for (Vehicle vehicle : vehicles) {
            if (vehicle.getId() == vehicleId) {
                return vehicle;
            }
        }
        return null;
    }
}
