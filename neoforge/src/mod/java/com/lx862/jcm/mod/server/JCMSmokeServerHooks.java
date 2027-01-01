package com.lx862.jcm.mod.server;

import com.lx862.jcm.mixin.modded.mtr.MTRMainAccessor;
import com.lx862.jcm.mixin.modded.tsc.MainAccessorMixin;
import com.lx862.jcm.mod.Constants;
import org.mtr.core.data.Depot;
import java.util.Set;
import java.util.TreeSet;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent;
import org.mtr.core.Main;
import org.mtr.core.data.Siding;
import org.mtr.core.data.Vehicle;
import org.mtr.core.simulation.Simulator;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;

@EventBusSubscriber(modid = Constants.MOD_ID)
public final class JCMSmokeServerHooks {
    private static final Logger LOGGER = LoggerFactory.getLogger(Constants.MOD_NAME);

    private static boolean networkSummaryLogged;
    private static int nextVehicleStateLogTick;
    private static int nextPendingVehicleLogTick;

    private JCMSmokeServerHooks() {
    }

    @SubscribeEvent
    public static void onServerStarting(ServerStartingEvent event) {
        networkSummaryLogged = false;
        nextVehicleStateLogTick = 0;
        nextPendingVehicleLogTick = 0;
    }

    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        networkSummaryLogged = false;
        nextVehicleStateLogTick = 0;
        nextPendingVehicleLogTick = 0;
    }

    @SubscribeEvent
    public static void onServerTickPost(ServerTickEvent.Post event) {
        if (!smokeEnabled()) {
            return;
        }

        ObjectImmutableList<Simulator> simulators = getSimulators();
        if (!networkSummaryLogged && !simulators.isEmpty()) {
            for (Simulator simulator : simulators) {
                LOGGER.info(
                        "JCM server smoke network summary: dimension={}, stations={}, platforms={}, sidings={}, routes={}, depots={}, vehicles={}, carIds={}",
                        simulator.dimension,
                        simulator.stations.size(),
                        simulator.platforms.size(),
                        simulator.sidings.size(),
                        simulator.routes.size(),
                        simulator.depots.size(),
                        countVehicles(simulator),
                        String.join(",", collectVehicleCarIds(simulator)));
            }
            networkSummaryLogged = true;
        }

        String expectedVehicleCarId = getSmokeConfig("JCM_SERVER_SMOKE_EXPECT_VEHICLE_CAR_ID");
        int currentTick = event.getServer().getTickCount();
        for (Simulator simulator : simulators) {
            Set<String> carIds = collectVehicleCarIds(simulator);
            int vehicleCount = countVehicles(simulator);
            if (vehicleCount <= 0) {
                logPendingVehicleState(event, simulator);
                continue;
            }

            boolean loaded = expectedVehicleCarId == null || expectedVehicleCarId.isBlank() || carIds.contains(expectedVehicleCarId);
            if (currentTick < nextVehicleStateLogTick) {
                continue;
            }

            nextVehicleStateLogTick = currentTick + 100;
            LOGGER.info(
                    "JCM server smoke vehicle readiness: dimension={}, expectedCarId={}, loaded={}, vehicles={}, carIds={}",
                    simulator.dimension,
                    expectedVehicleCarId == null ? "" : expectedVehicleCarId,
                    loaded,
                    vehicleCount,
                    String.join(",", carIds));
        }
    }

    private static void logPendingVehicleState(ServerTickEvent.Post event, Simulator simulator) {
        int currentTick = event.getServer().getTickCount();
        if (currentTick < nextPendingVehicleLogTick) {
            return;
        }

        nextPendingVehicleLogTick = currentTick + 100;

        StringBuilder depotSummary = new StringBuilder();
        for (Depot depot : simulator.depots) {
            long[] failedPlatformIds = {0L, 0L};
            int[] failedSidingCount = {0};
            depot.getFailedPlatformIds(
                    (startId, endId) -> {
                        failedPlatformIds[0] = startId;
                        failedPlatformIds[1] = endId;
                    },
                    failedCount -> failedSidingCount[0] = failedCount);
            if (!depotSummary.isEmpty()) {
                depotSummary.append(" | ");
            }
            depotSummary.append(depot.getName())
                    .append("{routes=").append(depot.getRouteIds().size())
                    .append(", path=").append(depot.getPath().size())
                    .append(", status=").append(depot.getLastGeneratedStatus())
                    .append(", failedStart=").append(failedPlatformIds[0])
                    .append(", failedEnd=").append(failedPlatformIds[1])
                    .append(", failedSidings=").append(failedSidingCount[0])
                    .append(", repeat=").append(depot.getRepeatInfinitely())
                    .append(", freq0=").append(depot.getFrequency(0))
                    .append('}');
        }

        StringBuilder sidingSummary = new StringBuilder();
        for (Siding siding : simulator.sidings) {
            if (!sidingSummary.isEmpty()) {
                sidingSummary.append(" | ");
            }
            sidingSummary.append(siding.getName())
                    .append("{cars=").append(siding.getVehicleCars().size())
                    .append(", max=").append(siding.getMaxVehicles())
                    .append(", unlimited=").append(siding.getIsUnlimited())
                    .append(", manual=").append(siding.getIsManual())
                    .append(", depot=").append(siding.getDepotName())
                    .append(", railLength=").append(Math.round(siding.getRailLength()))
                    .append('}');
        }

        LOGGER.info(
                "JCM server smoke pending vehicle state: dimension={}, depots=[{}], sidings=[{}]",
                simulator.dimension,
                depotSummary,
                sidingSummary);
    }

    private static ObjectImmutableList<Simulator> getSimulators() {
        Main main = MTRMainAccessor.getMain();
        if (main == null) {
            return ObjectImmutableList.of();
        }

        return ((MainAccessorMixin) main).getSimulators();
    }

    private static int countVehicles(Simulator simulator) {
        Set<Long> vehicleIds = new TreeSet<>();
        for (Siding siding : simulator.sidings) {
            siding.iterateVehicles(vehicle -> vehicleIds.add(vehicle.getId()));
        }
        return vehicleIds.size();
    }

    private static Set<String> collectVehicleCarIds(Simulator simulator) {
        Set<String> carIds = new TreeSet<>();
        for (Siding siding : simulator.sidings) {
            siding.iterateVehicles(vehicle -> collectVehicleCarIds(vehicle, carIds));
        }
        return carIds;
    }

    private static void collectVehicleCarIds(Vehicle vehicle, Set<String> carIds) {
        vehicle.vehicleExtraData.immutableVehicleCars.forEach(vehicleCar -> carIds.add(vehicleCar.getVehicleId()));
    }

    private static boolean smokeEnabled() {
        String enabled = getSmokeConfig("JCM_SERVER_SMOKE_ENABLE");
        return enabled != null && enabled.equalsIgnoreCase("true");
    }

    private static String getSmokeConfig(String key) {
        String propertyValue = System.getProperty(key);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }
        return System.getenv(key);
    }
}
