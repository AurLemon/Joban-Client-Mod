package com.lx862.jcm.mod.scripting.vehicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class VehicleRuntimeStopAssemblerTest {

    @Test
    void appendRuntimeStopLinksRoundUpRouteWhenPreviousStopWasMarkedAsSwitchover() {
        List<VehicleDataCache.FullStop> allStops = new ArrayList<>();
        VehicleDataCache.FullStop previousStop = fullStop("Central");
        VehicleDataCache.FullStop nextStop = fullStop("Harbor");
        allStops.add(previousStop);

        VehicleDataCache.FullStop returned = VehicleRuntimeStopAssembler.appendRuntimeStop(
                allStops,
                previousStop,
                new SimplifiedStopData("Airport", "", 11L, 21L, 10D, false, true),
                nextStop);

        assertSame(previousStop, returned);
        assertEquals(1, allStops.size());
        assertSame(nextStop, previousStop.roundUpRoute);
        assertTrue(previousStop.reverseAtPlatform);
        assertTrue(previousStop.isRouteSwitchoverStop);
    }

    @Test
    void appendRuntimeStopAppendsNormallyWhenPreviousStopWasNotMarkedAsSwitchover() {
        List<VehicleDataCache.FullStop> allStops = new ArrayList<>();
        VehicleDataCache.FullStop previousStop = fullStop("Central");
        VehicleDataCache.FullStop nextStop = fullStop("Harbor");
        allStops.add(previousStop);

        VehicleDataCache.FullStop returned = VehicleRuntimeStopAssembler.appendRuntimeStop(
                allStops,
                previousStop,
                new SimplifiedStopData("Airport", "", 11L, 21L, 10D, false, false),
                nextStop);

        assertSame(nextStop, returned);
        assertEquals(2, allStops.size());
        assertFalse(previousStop.isRouteSwitchoverStop);
        assertSame(nextStop, allStops.get(1));
    }

    private static VehicleDataCache.FullStop fullStop(String stationName) {
        return new VehicleDataCache.FullStop(
                null,
                null,
                null,
                stationName,
                "Destination",
                "",
                100D,
                false);
    }
}
