package com.lx862.jcm.mod.networking;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;

import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import org.junit.jupiter.api.Test;

class ScriptingStopsBuilderSupportTest {

    @Test
    void createStopPreservesProvidedFields() {
        SimplifiedStopData stop = ScriptingStopsBuilderSupport.createStop(
                "Airport",
                "Express",
                9001L,
                3001L,
                123.5D,
                true);

        assertEquals("Airport", stop.destination);
        assertEquals("Express", stop.customDestination);
        assertEquals(9001L, stop.stationId);
        assertEquals(3001L, stop.platformId);
        assertEquals(123.5D, stop.distance);
        assertEquals(true, stop.turnbackPlatform);
        assertFalse(stop.routeSwitchover);
    }

    @Test
    void createStopCanRebuildSharedPlatformForNextRouteMetadata() {
        SimplifiedStopData previousRouteStop = ScriptingStopsBuilderSupport.createStop(
                "Airport",
                "Express",
                9001L,
                3001L,
                200D,
                false);
        SimplifiedStopData nextRouteStop = ScriptingStopsBuilderSupport.createStop(
                "Depot",
                "Local",
                9001L,
                3001L,
                200D,
                false);

        assertEquals(3001L, previousRouteStop.platformId);
        assertEquals(3001L, nextRouteStop.platformId);
        assertEquals("Airport", previousRouteStop.destination);
        assertEquals("Depot", nextRouteStop.destination);
        assertEquals("Express", previousRouteStop.customDestination);
        assertEquals("Local", nextRouteStop.customDestination);
    }
}
