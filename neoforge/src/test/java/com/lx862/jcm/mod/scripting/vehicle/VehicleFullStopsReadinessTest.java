package com.lx862.jcm.mod.scripting.vehicle;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class VehicleFullStopsReadinessTest {

    @Test
    void staysReadyWhenAllRequirementsPass() {
        VehicleFullStopsReadiness readiness = new VehicleFullStopsReadiness(true);

        readiness.require(true);
        readiness.require(true);

        assertTrue(readiness.isReady());
    }

    @Test
    void becomesNotReadyAfterAnyMissingRequirement() {
        VehicleFullStopsReadiness readiness = new VehicleFullStopsReadiness(true);

        readiness.require(true);
        readiness.require(false);
        readiness.require(true);

        assertFalse(readiness.isReady());
    }
}
