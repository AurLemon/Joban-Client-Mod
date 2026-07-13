package com.lx862.jcm.mod.scripting.vehicle;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;
import org.junit.jupiter.api.Test;

class VehicleStopsRequestTrackerTest {

    @Test
    void requestsAgainWhenVehicleMovesToAnotherSiding() {
        VehicleStopsRequestTracker tracker = new VehicleStopsRequestTracker();

        assertTrue(tracker.shouldRequest(100L, 200L, 0L));

        tracker.put(100L, 200L, new SimplifiedStopsData(), 0L);

        assertFalse(tracker.shouldRequest(100L, 200L, 0L));
        assertTrue(tracker.shouldRequest(100L, 201L, 0L));
    }

    @Test
    void returnsStoredStopsDataForMatchingVehicle() {
        VehicleStopsRequestTracker tracker = new VehicleStopsRequestTracker();
        SimplifiedStopsData stopsData = new SimplifiedStopsData();

        tracker.put(100L, 200L, stopsData, 0L);

        assertSame(stopsData, tracker.get(100L));
    }

    @Test
    void doesNotImmediatelyRetryPendingRequestForSameSiding() {
        VehicleStopsRequestTracker tracker = new VehicleStopsRequestTracker();

        tracker.markPending(100L, 200L, 10L);

        assertFalse(tracker.shouldRequest(100L, 200L, 10L));
        assertFalse(tracker.shouldRequest(100L, 200L, 10L + VehicleStopsRequestTracker.PENDING_RETRY_TICKS - 1));
    }

    @Test
    void retriesPendingRequestAfterTimeout() {
        VehicleStopsRequestTracker tracker = new VehicleStopsRequestTracker();

        tracker.markPending(100L, 200L, 10L);

        assertTrue(tracker.shouldRequest(100L, 200L, 10L + VehicleStopsRequestTracker.PENDING_RETRY_TICKS));
    }
}
