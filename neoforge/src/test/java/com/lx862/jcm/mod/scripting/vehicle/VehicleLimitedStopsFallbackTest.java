package com.lx862.jcm.mod.scripting.vehicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class VehicleLimitedStopsFallbackTest {

    @Test
    void marksFallbackSnapshotAsNotFullyReady() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot = VehicleRuntimeStopSnapshotBuilder.build(
                2,
                List.of(
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(11L, 101L, 1001L, "Central", "Airport", "", -1D, false, false),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(12L, 102L, 1002L, "Harbor", "Depot", "", -1D, false, false)),
                false);

        assertEquals(2, snapshot.routeCount());
        assertEquals(2, snapshot.stopCount());
        assertFalse(snapshot.fullStopsReady());
        assertEquals(-1D, snapshot.stops().get(0).distance());
    }

    @Test
    void limitedFallbackCanStillCarrySwitchoverSemantics() {
        VehicleRuntimeStopSnapshotBuilder.StopSnapshot snapshot = VehicleRuntimeStopSnapshotBuilder.build(
                2,
                List.of(
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(11L, 101L, 1001L, "Central", "Airport", "", -1D, false, true),
                        new VehicleRuntimeStopSnapshotBuilder.SourceStop(12L, 102L, 1002L, "Harbor", "Depot", "", -1D, false, false)),
                false);

        assertTrue(snapshot.stops().get(0).routeSwitchover());
        assertEquals("Harbor", snapshot.stops().get(1).stationName());
    }

    @Test
    void helperMarksDuplicatePlatformAsRouteSwitchoverWithoutAppendingNewStop() {
        List<VehicleDataCache.FullStop> allStops = new ArrayList<>();
        VehicleDataCache.FullStop first = new VehicleDataCache.FullStop(null, null, null, "Central", "Airport", "", -1D, false);
        VehicleDataCache.FullStop second = new VehicleDataCache.FullStop(null, null, null, "Harbor", "Depot", "", -1D, false);
        allStops.add(first);

        VehicleStopRouteSwitchoverHelper.appendStopWithRouteSwitchover(
                allStops,
                second,
                1001L,
                1001L,
                (previousStop, currentStop) -> {
                    previousStop.roundUpRoute = currentStop;
                    previousStop.reverseAtPlatform = true;
                    previousStop.isRouteSwitchoverStop = true;
                });

        assertEquals(1, allStops.size());
        assertTrue(first.isRouteSwitchoverStop);
        assertTrue(first.reverseAtPlatform);
        assertEquals(second, first.roundUpRoute);
    }
}
