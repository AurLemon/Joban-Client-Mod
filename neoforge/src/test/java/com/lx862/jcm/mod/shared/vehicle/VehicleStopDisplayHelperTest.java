package com.lx862.jcm.mod.shared.vehicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class VehicleStopDisplayHelperTest {

    @Test
    void skipsSwitchoverStopWhenPickingNextDisplayIndex() {
        List<TestStop> stops = List.of(
                new TestStop(1001L, 100D, true),
                new TestStop(1002L, 180D, false),
                new TestStop(1003L, 260D, false));

        int nextIndex = VehicleStopDisplayHelper.findNextDisplayStopIndex(stops, 90D, 1001L, 0D);

        assertEquals(1, nextIndex);
    }

    @Test
    void nextDisplayIndexStillPointsAtClosestUpcomingStop() {
        List<TestStop> stops = List.of(
                new TestStop(1001L, 100D, false),
                new TestStop(1002L, 180D, false),
                new TestStop(1001L, 260D, false));

        int nextIndex = VehicleStopDisplayHelper.findNextDisplayStopIndex(stops, 150D, 1001L, 0D);

        assertEquals(1, nextIndex);
        assertTrue(VehicleStopDisplayHelper.hasEffectiveCurrentPlatformMatch(stops, 1001L, 150D));
        assertTrue(VehicleStopDisplayHelper.hasSelectorCurrentPlatformMatch(stops, 1001L, 150D));
    }

    @Test
    void overrunToleranceKeepsBarelyPassedStopAsCurrentDisplayIndex() {
        List<TestStop> stops = List.of(
                new TestStop(1001L, 100D, false),
                new TestStop(1002L, 180D, false));

        assertEquals(0, VehicleStopDisplayHelper.findNextDisplayStopIndex(stops, 100.2D, 1001L, 0.5D));
        assertEquals(1, VehicleStopDisplayHelper.findNextDisplayStopIndex(stops, 100.6D, 1001L, 0.5D));
    }

    @Test
    void doesNotTreatSwitchoverOnlyPlatformAsEffectiveCurrentPlatform() {
        List<TestStop> stops = List.of(
                new TestStop(1001L, 100D, true),
                new TestStop(1002L, 180D, false));

        assertFalse(VehicleStopDisplayHelper.hasEffectiveCurrentPlatformMatch(stops, 1001L, 50D));
        assertFalse(VehicleStopDisplayHelper.hasSelectorCurrentPlatformMatch(stops, 1001L, 50D));
        assertEquals(1, VehicleStopDisplayHelper.findNextDisplayStopIndex(stops, 50D, 1001L, 0D));
    }

    @Test
    void fallsBackToNonSwitchoverCurrentPlatformWhenDistanceIsUnavailable() {
        List<TestStop> stops = List.of(
                new TestStop(1001L, -1D, true),
                new TestStop(1001L, -1D, false),
                new TestStop(1002L, -1D, false));

        int nextIndex = VehicleStopDisplayHelper.findNextDisplayStopIndex(stops, 0D, 1001L, 0D);

        assertEquals(1, nextIndex);
    }

    @Test
    void selectorMatchRejectsPassedDuplicatePlatformWhenOnlyLaterDuplicateRemains() {
        List<TestStop> stops = List.of(
                new TestStop(1001L, 100D, false),
                new TestStop(1002L, 180D, false),
                new TestStop(1001L, 320D, false));

        assertTrue(VehicleStopDisplayHelper.hasEffectiveCurrentPlatformMatch(stops, 1001L, 150D));
        assertTrue(VehicleStopDisplayHelper.hasSelectorCurrentPlatformMatch(stops, 1001L, 150D));
        assertFalse(VehicleStopDisplayHelper.hasSelectorCurrentPlatformMatch(stops, 1001L, 350D));
    }

    private record TestStop(long displayPlatformId, double displayDistance, boolean displayRouteSwitchover)
            implements VehicleStopDisplayHelper.StopView {
    }
}
