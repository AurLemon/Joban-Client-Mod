package com.lx862.jcm.mod.scripting.vehicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;

class VehicleStopRouteSwitchoverHelperTest {

    @Test
    void appendStopWithRouteSwitchoverAddsStopWhenPlatformChanges() {
        List<TestStop> allStops = new ArrayList<>();
        TestStop stop = new TestStop("A", false);

        VehicleStopRouteSwitchoverHelper.appendStopWithRouteSwitchover(
                allStops,
                stop,
                1001L,
                1002L,
                VehicleStopRouteSwitchoverHelperTest::markSwitchover);

        assertEquals(1, allStops.size());
        assertSame(stop, allStops.get(0));
        assertFalse(stop.reverseAtPlatform);
        assertFalse(stop.isRouteSwitchoverStop);
        assertNull(stop.roundUpRoute);
    }

    @Test
    void appendStopWithRouteSwitchoverLinksPreviousStopWhenPlatformRepeats() {
        List<TestStop> allStops = new ArrayList<>();
        TestStop previousStop = new TestStop("A", true);
        TestStop switchoverStop = new TestStop("B", false);
        allStops.add(previousStop);

        VehicleStopRouteSwitchoverHelper.appendStopWithRouteSwitchover(
                allStops,
                switchoverStop,
                1001L,
                1001L,
                VehicleStopRouteSwitchoverHelperTest::markSwitchover);

        assertEquals(1, allStops.size());
        assertSame(switchoverStop, previousStop.roundUpRoute);
        assertTrue(previousStop.reverseAtPlatform);
        assertTrue(previousStop.isRouteSwitchoverStop);
        assertTrue(previousStop.turnbackPlatform);
        assertFalse(switchoverStop.reverseAtPlatform);
        assertFalse(switchoverStop.isRouteSwitchoverStop);
        assertFalse(switchoverStop.turnbackPlatform);
    }

    @Test
    void appendStopWithRouteSwitchoverFallsBackToAppendWhenNoPreviousStopExists() {
        List<TestStop> allStops = new ArrayList<>();
        TestStop stop = new TestStop("A", false);

        VehicleStopRouteSwitchoverHelper.appendStopWithRouteSwitchover(
                allStops,
                stop,
                1001L,
                1001L,
                VehicleStopRouteSwitchoverHelperTest::markSwitchover);

        assertEquals(1, allStops.size());
        assertSame(stop, allStops.get(0));
        assertFalse(stop.reverseAtPlatform);
        assertFalse(stop.isRouteSwitchoverStop);
        assertNull(stop.roundUpRoute);
    }

    @Test
    void appendStopWithRouteSwitchoverReplacesRoundUpRouteOnRepeatedSwitchover() {
        List<TestStop> allStops = new ArrayList<>();
        TestStop previousStop = new TestStop("A", false);
        TestStop firstSwitchoverStop = new TestStop("B", false);
        TestStop secondSwitchoverStop = new TestStop("C", false);
        allStops.add(previousStop);

        VehicleStopRouteSwitchoverHelper.appendStopWithRouteSwitchover(
                allStops,
                firstSwitchoverStop,
                1001L,
                1001L,
                VehicleStopRouteSwitchoverHelperTest::markSwitchover);
        VehicleStopRouteSwitchoverHelper.appendStopWithRouteSwitchover(
                allStops,
                secondSwitchoverStop,
                1001L,
                1001L,
                VehicleStopRouteSwitchoverHelperTest::markSwitchover);

        assertEquals(1, allStops.size());
        assertSame(secondSwitchoverStop, previousStop.roundUpRoute);
        assertTrue(previousStop.reverseAtPlatform);
        assertTrue(previousStop.isRouteSwitchoverStop);
    }

    private static void markSwitchover(TestStop previousStop, TestStop currentStop) {
        previousStop.roundUpRoute = currentStop;
        previousStop.reverseAtPlatform = true;
        previousStop.isRouteSwitchoverStop = true;
    }

    private static final class TestStop {
        private final String stationName;
        private final boolean turnbackPlatform;
        private TestStop roundUpRoute;
        private boolean reverseAtPlatform;
        private boolean isRouteSwitchoverStop;

        private TestStop(String stationName, boolean turnbackPlatform) {
            this.stationName = stationName;
            this.turnbackPlatform = turnbackPlatform;
        }
    }
}
