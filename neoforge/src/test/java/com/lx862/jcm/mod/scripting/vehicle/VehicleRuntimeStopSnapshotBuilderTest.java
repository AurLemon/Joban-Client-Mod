package com.lx862.jcm.mod.scripting.vehicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lx862.jcm.mod.shared.mtr.RouteInterchangeData;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.Test;

class VehicleRuntimeStopSnapshotBuilderTest {

    @Test
    void buildReturnsRuntimeStopSnapshotWithPreservedSemantics() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot = VehicleRuntimeStopSnapshotBuilder.build(
                2,
                List.of(
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(
                                11L,
                                101L,
                                1001L,
                                "Central",
                                "Airport",
                                "Express",
                                "Terminal",
                                1200D,
                                false,
                                true,
                                true,
                                12L,
                                1002L,
                                "Harbor",
                                List.of(new RouteInterchangeData(0x123456, "Blue Line")),
                                Map.of("Transfer", List.of(new RouteInterchangeData(0x654321, "Airport Express")))),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(12L, 102L, 1002L, "Harbor", "Depot", "", 2400D, true, false)),
                true);

        assertEquals(2, snapshot.routeCount());
        assertEquals(2, snapshot.stopCount());
        assertTrue(snapshot.fullStopsReady());
        assertEquals(2, snapshot.stops().size());

        VehicleRuntimeBridge.VehicleRuntimeStop firstStop = snapshot.stops().get(0);
        assertEquals(11L, firstStop.routeId());
        assertEquals(101L, firstStop.stationId());
        assertEquals(1001L, firstStop.platformId());
        assertEquals("Central", firstStop.stationName());
        assertEquals("Airport", firstStop.destination());
        assertEquals("Express", firstStop.customDestination());
        assertEquals("Terminal", firstStop.destinationStationName());
        assertEquals(1200D, firstStop.distance());
        assertFalse(firstStop.turnbackPlatform());
        assertTrue(firstStop.routeSwitchover());
        assertTrue(firstStop.reverseAtPlatform());
        assertEquals(12L, firstStop.roundUpRouteId());
        assertEquals(1002L, firstStop.roundUpRoutePlatformId());
        assertEquals("Harbor", firstStop.roundUpRouteStationName());
        assertEquals(1, firstStop.routeInterchanges().size());
        assertEquals(1, firstStop.connectingInterchangeCount());

        VehicleRuntimeBridge.VehicleRuntimeStop secondStop = snapshot.stops().get(1);
        assertEquals(12L, secondStop.routeId());
        assertEquals(102L, secondStop.stationId());
        assertEquals(1002L, secondStop.platformId());
        assertEquals("Harbor", secondStop.stationName());
        assertEquals("Depot", secondStop.destination());
        assertEquals("", secondStop.customDestination());
        assertEquals(2400D, secondStop.distance());
        assertTrue(secondStop.turnbackPlatform());
        assertFalse(secondStop.routeSwitchover());
        assertFalse(secondStop.reverseAtPlatform());
    }

    @Test
    void buildHandlesMissingFullStops() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot =
                VehicleRuntimeStopSnapshotBuilder.build(0, List.of(), false);

        assertEquals(0, snapshot.routeCount());
        assertEquals(0, snapshot.stopCount());
        assertFalse(snapshot.fullStopsReady());
        assertTrue(snapshot.stops().isEmpty());
    }

    @Test
    void runtimeBridgePreservesPartialDataReadiness() {
        VehicleDataCache.FullStopsData stopsData = new VehicleDataCache.FullStopsData(null, new VehicleFullStopsReadiness(false));
        stopsData.isFullData = false;
        stopsData.routeToRun.add(11L);
        stopsData.allStops.add(new VehicleDataCache.FullStop(
                null,
                null,
                null,
                "Central",
                "Airport",
                "",
                1200D,
                false));

        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot =
                VehicleRuntimeBridge.VehicleRuntimeState.buildStopSnapshot(stopsData);

        assertEquals(1, snapshot.routeCount());
        assertEquals(1, snapshot.stopCount());
        assertFalse(snapshot.fullStopsReady());
        assertEquals("Central", snapshot.stops().get(0).stationName());
        assertNull(stopsData.siding);
    }

    @Test
    void routeResolutionPrefersNextStopByRailProgressWhenDistancesAvailable() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot = VehicleRuntimeStopSnapshotBuilder.build(
                2,
                List.of(
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(11L, 101L, 1001L, "Central", "Airport", "", 100D, false, false),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(22L, 102L, 1002L, "Harbor", "Depot", "", 200D, false, false)),
                false);

        long resolved = VehicleRuntimeBridge.VehicleRuntimeState.resolveCurrentRouteId(99L, 1001L, snapshot, 150D);

        assertEquals(22L, resolved);
    }

    @Test
    void routeResolutionSkipsSwitchoverStopWhenChoosingFallbackRoute() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot = VehicleRuntimeStopSnapshotBuilder.build(
                2,
                List.of(
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(11L, 101L, 1001L, "Turnback", "Airport", "", -1D, false, true),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(22L, 102L, 1002L, "Harbor", "Depot", "", -1D, false, false)),
                false);

        long resolved = VehicleRuntimeBridge.VehicleRuntimeState.resolveCurrentRouteId(99L, 0L, snapshot, 0D);

        assertEquals(22L, resolved);
    }

    @Test
    void routeResolutionSkipsForwardPastSwitchoverStopWhenUsingRailProgress() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot = VehicleRuntimeStopSnapshotBuilder.build(
                3,
                List.of(
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(11L, 101L, 1001L, "Central", "Airport", "", 100D, false, false),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(22L, 102L, 1002L, "Turnback", "Depot", "", 200D, false, true),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(33L, 103L, 1003L, "Harbor", "Terminal", "", 300D, false, false)),
                false);

        long resolved = VehicleRuntimeBridge.VehicleRuntimeState.resolveCurrentRouteId(99L, 1001L, snapshot, 150D);

        assertEquals(33L, resolved);
    }

    @Test
    void routeResolutionDoesNotUseCurrentPlatformMatchFromSwitchoverStop() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot = VehicleRuntimeStopSnapshotBuilder.build(
                2,
                List.of(
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(11L, 101L, 1001L, "Turnback", "Airport", "", -1D, false, true),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(22L, 102L, 1002L, "Harbor", "Depot", "", -1D, false, false)),
                false);

        long resolved = VehicleRuntimeBridge.VehicleRuntimeState.resolveCurrentRouteId(99L, 1001L, snapshot, 0D);

        assertEquals(22L, resolved);
    }

    @Test
    void routeResolutionUsesLastRouteWhenRailProgressPassedEntireRoute() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot = VehicleRuntimeStopSnapshotBuilder.build(
                2,
                List.of(
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(11L, 101L, 1001L, "Central", "Airport", "", 100D, false, false),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(22L, 102L, 1002L, "Harbor", "Depot", "", 200D, false, false)),
                false);

        long resolved = VehicleRuntimeBridge.VehicleRuntimeState.resolveCurrentRouteId(99L, 0L, snapshot, 300D);

        assertEquals(22L, resolved);
    }

    @Test
    void routeResolutionFallsBackToVehicleExtraDataWhenSnapshotHasNoRouteIds() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot = VehicleRuntimeStopSnapshotBuilder.build(
                1,
                List.of(
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(0L, 101L, 1001L, "Central", "Airport", "", -1D, false, false)),
                false);

        long resolved = VehicleRuntimeBridge.VehicleRuntimeState.resolveCurrentRouteId(99L, 1001L, snapshot, 0D);

        assertEquals(99L, resolved);
    }

    @Test
    void limitedFallbackDoesNotOverrideVehicleExtraRouteWithoutCurrentPlatformEvidence() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot = VehicleRuntimeStopSnapshotBuilder.build(
                3,
                List.of(
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(11L, 101L, 1001L, "Central", "Airport", "", -1D, false, false),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(22L, 102L, 1002L, "Harbor", "Depot", "", -1D, false, false),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(33L, 103L, 1003L, "Terminal", "Depot", "", -1D, false, false)),
                false);

        long resolved = VehicleRuntimeBridge.VehicleRuntimeState.resolveCurrentRouteId(99L, 9999L, snapshot, 0D);

        assertEquals(99L, resolved);
    }

    @Test
    void staleCurrentPlatformDoesNotOverrideLastRouteAfterRouteFinished() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot = VehicleRuntimeStopSnapshotBuilder.build(
                3,
                List.of(
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(11L, 101L, 1001L, "Central", "Airport", "", 100D, false, false),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(22L, 102L, 1002L, "Harbor", "Depot", "", 200D, false, false),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(33L, 103L, 1003L, "Terminal", "Depot", "", 300D, false, false)),
                true);

        long resolved = VehicleRuntimeBridge.VehicleRuntimeState.resolveCurrentRouteId(99L, 1001L, snapshot, 350D);

        assertEquals(33L, resolved);
    }

    @Test
    void currentPlatformRouteResolutionUsesLaterDuplicatePlatformWhenEarlierStopWasPassed() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot = VehicleRuntimeStopSnapshotBuilder.build(
                3,
                List.of(
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(11L, 101L, 1001L, "Central", "Airport", "", 100D, false, false),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(22L, 102L, 1002L, "Harbor", "Depot", "", 200D, false, false),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(33L, 103L, 1001L, "Central Return", "Terminal", "", 300D, false, false)),
                true);

        long resolved = VehicleRuntimeBridge.VehicleRuntimeState.resolveCurrentRouteId(99L, 1001L, snapshot, 150D);

        assertEquals(22L, resolved);
    }
}
