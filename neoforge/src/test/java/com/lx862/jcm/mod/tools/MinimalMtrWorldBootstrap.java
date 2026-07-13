package com.lx862.jcm.mod.tools;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import org.mtr.core.data.Depot;
import org.mtr.core.data.PathData;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Position;
import org.mtr.core.data.Rail;
import org.mtr.core.data.Route;
import org.mtr.core.data.RoutePlatformData;
import org.mtr.core.data.RouteType;
import org.mtr.core.data.Siding;
import org.mtr.core.data.Station;
import org.mtr.core.data.TransportMode;
import org.mtr.core.data.VehicleCar;
import org.mtr.core.simulation.Simulator;
import org.mtr.core.tool.Angle;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;

public final class MinimalMtrWorldBootstrap {
    private static final String[] DIMENSIONS = {
            "minecraft/overworld",
            "minecraft/the_nether",
            "minecraft/the_end"
    };

    private MinimalMtrWorldBootstrap() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length < 1 || args.length > 2) {
            throw new IllegalArgumentException("Usage: MinimalMtrWorldBootstrap <mtrRoot> [dimension]");
        }

        Path mtrRoot = Path.of(args[0]).toAbsolutePath().normalize();
        String dimension = args.length >= 2 ? args[1] : DIMENSIONS[0];
        Files.createDirectories(mtrRoot.resolve(dimension));

        Simulator simulator = new Simulator(dimension, DIMENSIONS, mtrRoot, false);
        reset(simulator);

        Station stationA = buildStation(simulator, "Smoke Station A", 0x1E88E5, new Position(-4, 98, -4), new Position(24, 104, 4));
        Station stationB = buildStation(simulator, "Smoke Station B", 0x43A047, new Position(36, 98, -4), new Position(64, 104, 4));
        Depot depot = buildDepot(simulator, "Smoke Depot", 0xFB8C00, new Position(18, 98, -14), new Position(42, 104, -6));

        Position platformAStart = new Position(0, 100, 0);
        Position platformAEnd = new Position(20, 100, 0);
        Platform platformA = buildPlatform(simulator, "Smoke Platform A", 0x1E88E5, platformAStart, platformAEnd);
        platformA.setDwellTime(2000);
        Position platformBStart = new Position(40, 100, 0);
        Position platformBEnd = new Position(60, 100, 0);
        Platform platformB = buildPlatform(simulator, "Smoke Platform B", 0x43A047, platformBStart, platformBEnd);
        platformB.setDwellTime(2000);

        Position sidingStart = new Position(20, 100, -10);
        Position sidingEnd = new Position(40, 100, -10);
        Siding siding = buildSiding(simulator, "Smoke Siding", 0xFB8C00, sidingStart, sidingEnd);
        siding.setMaxVehicles(1);
        siding.setUnlimitedVehicles(false);
        siding.setVehicleCars(buildVehicleCars());

        Route route = buildRoute(simulator, "Smoke Route", "SMK", 0x1565C0, platformA, platformB);

        depot.getRouteIds().add(route.getId());
        depot.routes.add(route);
        route.depots.add(depot);

        simulator.stations.addAll(Arrays.asList(stationA, stationB));
        simulator.platforms.addAll(Arrays.asList(platformA, platformB));
        simulator.sidings.add(siding);
        simulator.routes.add(route);
        simulator.depots.add(depot);

        simulator.rails.add(buildPlatformRail(platformAStart, platformAEnd));
        simulator.rails.add(buildMainRail(new Position(20, 100, 0), new Position(40, 100, 0), Angle.E, Angle.W));
        simulator.rails.add(buildPlatformRail(platformBStart, platformBEnd));
        simulator.rails.add(buildMainRail(new Position(20, 100, -10), new Position(20, 100, 0), Angle.S, Angle.N));
        simulator.rails.add(buildMainRail(new Position(40, 100, 0), new Position(40, 100, -10), Angle.N, Angle.S));
        simulator.rails.add(buildSidingRail(sidingStart, sidingEnd));

        simulator.sync();
        simulator.save();
        simulator.stop();

        System.out.println(
                "Bootstrapped minimal MTR world at "
                        + mtrRoot
                        + " for "
                        + dimension
                        + " with stations="
                        + simulator.stations.size()
                        + ", platforms="
                        + simulator.platforms.size()
                        + ", sidings="
                        + simulator.sidings.size()
                        + ", routes="
                        + simulator.routes.size()
                        + ", depots="
                        + simulator.depots.size());
    }

    private static void reset(Simulator simulator) {
        simulator.stations.clear();
        simulator.platforms.clear();
        simulator.sidings.clear();
        simulator.routes.clear();
        simulator.depots.clear();
        simulator.rails.clear();
        simulator.homes.clear();
        simulator.landmarks.clear();
        simulator.lifts.clear();
    }

    private static Station buildStation(Simulator simulator, String name, int color, Position from, Position to) {
        Station station = new Station(simulator);
        station.setName(name);
        station.setColor(color);
        station.setCorners(from, to);
        return station;
    }

    private static Depot buildDepot(Simulator simulator, String name, int color, Position from, Position to) {
        Depot depot = new Depot(TransportMode.TRAIN, simulator);
        depot.setName(name);
        depot.setColor(color);
        depot.setCorners(from, to);
        depot.setUseRealTime(false);
        depot.setRepeatInfinitely(false);
        for (int hour = 0; hour < 24; hour++) {
            depot.setFrequency(hour, 300);
        }
        return depot;
    }

    private static Platform buildPlatform(Simulator simulator, String name, int color, Position from, Position to) {
        Platform platform = new Platform(from, to, TransportMode.TRAIN, simulator);
        platform.setName(name);
        platform.setColor(color);
        return platform;
    }

    private static Siding buildSiding(Simulator simulator, String name, int color, Position from, Position to) {
        double railLength = railLength(from, to);
        Siding siding = new Siding(from, to, railLength, TransportMode.TRAIN, simulator);
        siding.setName(name);
        siding.setColor(color);
        siding.setIsManual(false);
        siding.setAcceleration(1);
        siding.setDeceleration(1);
        siding.setMaxManualSpeed(20);
        siding.setManualToAutomaticTime(0);
        return siding;
    }

    private static Route buildRoute(
            Simulator simulator,
            String name,
            String routeNumber,
            int color,
            Platform platformA,
            Platform platformB) {
        Route route = new Route(TransportMode.TRAIN, simulator);
        route.setName(name);
        route.setColor(color);
        route.setRouteNumber(routeNumber);
        route.setRouteType(RouteType.NORMAL);
        route.getRoutePlatforms().add(new RoutePlatformData(platformA.getId()));
        route.getRoutePlatforms().add(new RoutePlatformData(platformB.getId()));
        return route;
    }

    private static Rail buildPlatformRail(Position from, Position to) {
        return Rail.newPlatformRail(
                from,
                Angle.E,
                to,
                Angle.W,
                Rail.Shape.QUADRATIC,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                new ObjectArrayList<>(),
                TransportMode.TRAIN);
    }

    private static Rail buildSidingRail(Position from, Position to) {
        return Rail.newSidingRail(
                from,
                Angle.E,
                to,
                Angle.W,
                Rail.Shape.QUADRATIC,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                new ObjectArrayList<>(),
                TransportMode.TRAIN);
    }

    private static Rail buildMainRail(Position from, Position to, Angle fromAngle, Angle toAngle) {
        return Rail.newRail(
                from,
                fromAngle,
                to,
                toAngle,
                Rail.Shape.QUADRATIC,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                0,
                new ObjectArrayList<>(),
                80,
                80,
                false,
                false,
                true,
                false,
                false,
                TransportMode.TRAIN);
    }

    private static ObjectArrayList<VehicleCar> buildVehicleCars() {
        ObjectArrayList<VehicleCar> vehicleCars = new ObjectArrayList<>();
        vehicleCars.add(new VehicleCar("sp1900_cab_1", 10, 2, 240, -4.0, 4.0, 1, 0));
        return vehicleCars;
    }

    private static double railLength(Position from, Position to) {
        long dx = to.getX() - from.getX();
        long dy = to.getY() - from.getY();
        long dz = to.getZ() - from.getZ();
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }

}
