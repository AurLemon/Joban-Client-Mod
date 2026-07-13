package com.lx862.jcm.mod.scripting.vehicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class VehicleRuntimeStateFieldsTest {

    @Test
    void storesExtendedVehicleRuntimeFields() {
        VehicleRuntimeBridge.VehicleRuntimeState state = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                34L,
                150D,
                true,
                true,
                1.25D,
                2.5D,
                33.3D,
                4,
                8,
                16.25D,
                true,
                false,
                2,
                3,
                false,
                List.of());

        assertEquals(150D, state.railProgress());
        assertTrue(state.terminating());
        assertTrue(state.currentlyManual());
        assertEquals(1.25D, state.acceleration());
        assertEquals(2.5D, state.deceleration());
        assertEquals(33.3D, state.maxManualSpeed());
        assertEquals(4, state.powerLevel());
        assertFalse(state.manualAllowed());
        assertEquals(-1, state.manualToAutomaticTime());
        assertFalse(state.fullStopsReady());
        assertEquals(0, state.departureIndex());
        assertEquals(0, state.doorValue());
        assertFalse(state.doorOpening());
        assertEquals(-1, state.totalDwellTime());
        assertEquals(0, state.elapsedDwellTime());
        assertFalse(state.clientPlayerRiding());
        assertEquals(-1, state.railIndex());
        assertEquals(0, state.railSpeedLimitKmh());
        assertEquals(0, state.railSpeedLimitPerTick());
        assertEquals("", state.primaryCarVehicleId());
        assertEquals(0, state.firstCarLength());
        assertEquals(0, state.firstCarWidth());
        assertEquals("", state.transportMode());
        assertFalse(state.leftDoorOpen());
        assertFalse(state.rightDoorOpen());
        assertEquals(0, state.firstCarRailProgress());
        assertEquals(0, state.lastCarRailProgress());
    }

    @Test
    void storesManualRuntimeFieldsWhenProvided() {
        VehicleRuntimeBridge.VehicleRuntimeState state = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                34L,
                150D,
                true,
                true,
                1.25D,
                2.5D,
                33.3D,
                4,
                8,
                16.25D,
                true,
                45,
                true,
                false,
                2,
                3,
                false,
                List.of(),
                123L,
                0.75D,
                true,
                40L,
                12L,
                true,
                7,
                80D,
                1.1111111111111112D,
                "joban_train_a",
                22.5D,
                3.2D,
                "TRAIN",
                true,
                false,
                150D,
                105D);

        assertTrue(state.manualAllowed());
        assertEquals(45, state.manualToAutomaticTime());
        assertEquals(123L, state.departureIndex());
        assertEquals(0.75D, state.doorValue());
        assertTrue(state.doorOpening());
        assertEquals(40L, state.totalDwellTime());
        assertEquals(12L, state.elapsedDwellTime());
        assertTrue(state.clientPlayerRiding());
        assertEquals(7, state.railIndex());
        assertEquals(80D, state.railSpeedLimitKmh());
        assertEquals(1.1111111111111112D, state.railSpeedLimitPerTick());
        assertEquals("joban_train_a", state.primaryCarVehicleId());
        assertEquals(22.5D, state.firstCarLength());
        assertEquals(3.2D, state.firstCarWidth());
        assertEquals("TRAIN", state.transportMode());
        assertTrue(state.leftDoorOpen());
        assertFalse(state.rightDoorOpen());
        assertEquals(150D, state.firstCarRailProgress());
        assertEquals(105D, state.lastCarRailProgress());
    }

    @Test
    void strictCurrentPlatformEffectivenessDependsOnRailProgress() {
        VehicleRuntimeBridge.VehicleRuntimeState current = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                345L,
                50D,
                false,
                false,
                1D,
                1D,
                33.3D,
                4,
                8,
                16.25D,
                true,
                false,
                2,
                2,
                false,
                List.of(
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Central", "Airport", "", 100D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 346L, "Harbor", "Depot", "", 200D, false, false)));
        VehicleRuntimeBridge.VehicleRuntimeState passed = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                345L,
                150D,
                false,
                false,
                1D,
                1D,
                33.3D,
                4,
                8,
                16.25D,
                true,
                false,
                2,
                2,
                false,
                List.of(
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Central", "Airport", "", 100D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 346L, "Harbor", "Depot", "", 200D, false, false)));

        assertTrue(current.hasStrictEffectiveCurrentPlatform());
        assertFalse(passed.hasStrictEffectiveCurrentPlatform());
    }

    @Test
    void selectorCurrentPlatformCanTrustDetachedCurrentPlatformWithoutContradictingStop() {
        VehicleRuntimeBridge.VehicleRuntimeState detached = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                300L,
                0D,
                false,
                false,
                1D,
                1D,
                33.3D,
                4,
                8,
                16.25D,
                true,
                false,
                2,
                2,
                false,
                List.of(
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 301L, "Central", "Airport", "", 100D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 302L, "Harbor", "Depot", "", 200D, false, false)));

        assertTrue(detached.hasSelectorCurrentPlatformMatch());
        assertFalse(detached.hasStrictEffectiveCurrentPlatform());
    }

    @Test
    void strictCurrentPlatformUsesLaterMatchingStopWhenEarlierDuplicateWasPassed() {
        VehicleRuntimeBridge.VehicleRuntimeState state = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                345L,
                150D,
                false,
                false,
                1D,
                1D,
                33.3D,
                4,
                8,
                16.25D,
                true,
                false,
                2,
                3,
                false,
                List.of(
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Central", "Airport", "", 100D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 346L, "Harbor", "Depot", "", 200D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 202L, 345L, "Central Return", "Airport", "", 300D, false, false)));

        assertTrue(state.hasStrictEffectiveCurrentPlatform());
    }

    @Test
    void selectorCurrentPlatformUsesLaterMatchingStopWhenEarlierDuplicateWasPassed() {
        VehicleRuntimeBridge.VehicleRuntimeState state = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                345L,
                150D,
                false,
                false,
                1D,
                1D,
                33.3D,
                4,
                8,
                16.25D,
                true,
                false,
                2,
                3,
                false,
                List.of(
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Central", "Airport", "", 100D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 346L, "Harbor", "Depot", "", 200D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 202L, 345L, "Central Return", "Airport", "", 300D, false, false)));

        assertTrue(state.hasSelectorCurrentPlatformMatch());
    }
}
