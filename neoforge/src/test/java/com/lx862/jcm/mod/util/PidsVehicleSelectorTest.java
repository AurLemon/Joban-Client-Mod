package com.lx862.jcm.mod.util;

import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class PidsVehicleSelectorTest {

    @Test
    void selectsVehicleByCurrentPlatformFirst() {
        VehicleRuntimeBridge.VehicleRuntimeState first = vehicle(20L, 300L, List.of(stop(301L), stop(302L)));
        VehicleRuntimeBridge.VehicleRuntimeState second = vehicle(10L, 400L, List.of(stop(401L)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{300L}),
                List.of(first, second));

        assertEquals(20L, selected.vehicleId());
    }

    @Test
    void selectsVehicleByUpcomingStopPlatformWhenCurrentPlatformDiffers() {
        VehicleRuntimeBridge.VehicleRuntimeState first = vehicle(20L, 999L, List.of(stop(555L), stop(556L)));
        VehicleRuntimeBridge.VehicleRuntimeState second = vehicle(10L, 400L, List.of(stop(401L)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{556L}),
                List.of(first, second));

        assertEquals(20L, selected.vehicleId());
    }

    @Test
    void fallsBackToSmallestVehicleIdWhenNoPlatformMatches() {
        VehicleRuntimeBridge.VehicleRuntimeState first = vehicle(20L, 300L, List.of(stop(301L)));
        VehicleRuntimeBridge.VehicleRuntimeState second = vehicle(10L, 400L, List.of(stop(401L)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{999L}),
                List.of(first, second));

        assertEquals(10L, selected.vehicleId());
    }

    @Test
    void returnsNullWhenNoVehiclesAvailable() {
        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{999L}),
                List.of());

        assertNull(selected);
    }

    @Test
    void ignoresSwitchoverStopWhenMatchingUpcomingPlatform() {
        VehicleRuntimeBridge.VehicleRuntimeState first = vehicle(
                20L,
                999L,
                List.of(
                        stop(555L, true),
                        stop(556L, false)));
        VehicleRuntimeBridge.VehicleRuntimeState second = vehicle(10L, 400L, List.of(stop(401L, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{556L}),
                List.of(first, second));

        assertEquals(20L, selected.vehicleId());
    }

    @Test
    void doesNotMatchPlatformUsingOnlySwitchoverStop() {
        VehicleRuntimeBridge.VehicleRuntimeState first = vehicle(
                20L,
                999L,
                List.of(stop(555L, true)));
        VehicleRuntimeBridge.VehicleRuntimeState second = vehicle(10L, 400L, List.of(stop(401L, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{555L}),
                List.of(first, second));

        assertEquals(10L, selected.vehicleId());
    }

    @Test
    void doesNotMatchAlreadyPassedPlatformWhenRailProgressMovedBeyondIt() {
        VehicleRuntimeBridge.VehicleRuntimeState first = vehicle(
                20L,
                999L,
                150D,
                List.of(
                        stop(555L, 100D, false),
                        stop(556L, 200D, false)));
        VehicleRuntimeBridge.VehicleRuntimeState second = vehicle(10L, 400L, List.of(stop(401L, 100D, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{555L}),
                List.of(first, second));

        assertEquals(10L, selected.vehicleId());
    }

    @Test
    void stillMatchesUpcomingPlatformAfterPassedStops() {
        VehicleRuntimeBridge.VehicleRuntimeState first = vehicle(
                20L,
                999L,
                150D,
                List.of(
                        stop(555L, 100D, false),
                        stop(556L, 200D, false)));
        VehicleRuntimeBridge.VehicleRuntimeState second = vehicle(10L, 400L, List.of(stop(401L, 100D, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{556L}),
                List.of(first, second));

        assertEquals(20L, selected.vehicleId());
    }

    @Test
    void doesNotMatchUsingCurrentPlatformIdWhenRailProgressAlreadyPassedIt() {
        VehicleRuntimeBridge.VehicleRuntimeState first = vehicle(
                20L,
                555L,
                150D,
                List.of(
                        stop(555L, 100D, false),
                        stop(556L, 200D, false)));
        VehicleRuntimeBridge.VehicleRuntimeState second = vehicle(10L, 400L, List.of(stop(401L, 100D, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{555L}),
                List.of(first, second));

        assertEquals(10L, selected.vehicleId());
    }

    @Test
    void stillMatchesCurrentPlatformIdWhenItIsTheNextEffectiveStop() {
        VehicleRuntimeBridge.VehicleRuntimeState first = vehicle(
                20L,
                555L,
                50D,
                List.of(
                        stop(555L, 100D, false),
                        stop(556L, 200D, false)));
        VehicleRuntimeBridge.VehicleRuntimeState second = vehicle(10L, 400L, List.of(stop(401L, 100D, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{555L}),
                List.of(first, second));

        assertEquals(20L, selected.vehicleId());
    }

    @Test
    void stillMatchesSlightlyOverrunUpcomingPlatformWithinLegacyTolerance() {
        VehicleRuntimeBridge.VehicleRuntimeState slightlyOverrun = vehicle(
                20L,
                999L,
                100.2D,
                List.of(
                        stop(555L, 100D, false),
                        stop(556L, 200D, false)));
        VehicleRuntimeBridge.VehicleRuntimeState other = vehicle(
                10L,
                400L,
                List.of(stop(401L, 100D, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{555L}),
                List.of(slightlyOverrun, other));

        assertEquals(20L, selected.vehicleId());
    }

    @Test
    void doesNotMatchCurrentPlatformIdUsingOnlySwitchoverStop() {
        VehicleRuntimeBridge.VehicleRuntimeState first = vehicle(
                20L,
                555L,
                50D,
                List.of(
                        stop(555L, 100D, true),
                        stop(556L, 200D, false)));
        VehicleRuntimeBridge.VehicleRuntimeState second = vehicle(10L, 400L, List.of(stop(401L, 100D, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{555L}),
                List.of(first, second));

        assertEquals(10L, selected.vehicleId());
    }

    @Test
    void prefersCloserUpcomingPlatformMatchOverEarlierCollectionOrder() {
        VehicleRuntimeBridge.VehicleRuntimeState farther = vehicle(
                20L,
                999L,
                50D,
                List.of(
                        stop(555L, 300D, false),
                        stop(556L, 400D, false)));
        VehicleRuntimeBridge.VehicleRuntimeState closer = vehicle(
                10L,
                999L,
                150D,
                List.of(
                        stop(555L, 200D, false),
                        stop(556L, 400D, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{555L}),
                List.of(farther, closer));

        assertEquals(10L, selected.vehicleId());
    }

    @Test
    void prefersEffectiveCurrentPlatformOverUpcomingStopMatch() {
        VehicleRuntimeBridge.VehicleRuntimeState upcomingOnly = vehicle(
                20L,
                999L,
                50D,
                List.of(stop(555L, 120D, false)));
        VehicleRuntimeBridge.VehicleRuntimeState currentPlatform = vehicle(
                10L,
                555L,
                50D,
                List.of(stop(555L, 200D, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{555L}),
                List.of(upcomingOnly, currentPlatform));

        assertEquals(10L, selected.vehicleId());
    }

    @Test
    void prefersUpcomingStopOverDetachedCurrentPlatformFallback() {
        VehicleRuntimeBridge.VehicleRuntimeState detached = vehicle(
                20L,
                555L,
                0D,
                List.of(stop(556L, 100D, false)));
        VehicleRuntimeBridge.VehicleRuntimeState upcoming = vehicle(
                10L,
                999L,
                50D,
                List.of(stop(555L, 120D, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{555L}),
                List.of(detached, upcoming));

        assertEquals(10L, selected.vehicleId());
    }

    @Test
    void currentPlatformCandidateIgnoresPassedDuplicatePlatformWhenRankingMatches() {
        VehicleRuntimeBridge.VehicleRuntimeState duplicatePlatform = vehicle(
                20L,
                555L,
                150D,
                List.of(
                        stop(555L, 100D, false),
                        stop(556L, 180D, false),
                        stop(555L, 320D, false)));
        VehicleRuntimeBridge.VehicleRuntimeState closerEffectiveCurrentPlatform = vehicle(
                10L,
                555L,
                50D,
                List.of(stop(555L, 170D, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{555L}),
                List.of(duplicatePlatform, closerEffectiveCurrentPlatform));

        assertEquals(10L, selected.vehicleId());
    }

    @Test
    void choosesGloballyBestMatchAcrossMultipleTargetPlatforms() {
        VehicleRuntimeBridge.VehicleRuntimeState weakerFirstPlatformMatch = vehicle(
                20L,
                999L,
                0D,
                List.of(stop(555L, 300D, false)));
        VehicleRuntimeBridge.VehicleRuntimeState strongerSecondPlatformMatch = vehicle(
                10L,
                666L,
                50D,
                List.of(stop(666L, 120D, false)));

        VehicleRuntimeBridge.VehicleRuntimeState selected = PidsVehicleSelector.selectNearestVehicle(
                new LongArrayList(new long[]{555L, 666L}),
                List.of(weakerFirstPlatformMatch, strongerSecondPlatformMatch));

        assertEquals(10L, selected.vehicleId());
    }

    private static VehicleRuntimeBridge.VehicleRuntimeState vehicle(
            long vehicleId,
            long currentPlatformId,
            List<VehicleRuntimeBridge.VehicleRuntimeStop> stops) {
        return vehicle(vehicleId, currentPlatformId, 0D, stops);
    }

    private static VehicleRuntimeBridge.VehicleRuntimeState vehicle(
            long vehicleId,
            long currentPlatformId,
            double railProgress,
            List<VehicleRuntimeBridge.VehicleRuntimeStop> stops) {
        return new VehicleRuntimeBridge.VehicleRuntimeState(
                vehicleId,
                1L,
                2L,
                currentPlatformId,
                railProgress,
                false,
                false,
                1D,
                1D,
                20D,
                2,
                8,
                12.5D,
                true,
                false,
                1,
                stops.size(),
                true,
                stops);
    }

    private static VehicleRuntimeBridge.VehicleRuntimeStop stop(long platformId) {
        return stop(platformId, 100D, false);
    }

    private static VehicleRuntimeBridge.VehicleRuntimeStop stop(long platformId, boolean routeSwitchover) {
        return stop(platformId, 100D, routeSwitchover);
    }

    private static VehicleRuntimeBridge.VehicleRuntimeStop stop(long platformId, double distance, boolean routeSwitchover) {
        return new VehicleRuntimeBridge.VehicleRuntimeStop(2L, 3L, platformId, "Station-" + platformId, "Dest-" + platformId, "", distance, false, routeSwitchover);
    }
}
