package com.lx862.jcm.mod.shared.vehicle;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

import java.util.List;
import org.junit.jupiter.api.Test;

class VehicleRouteResolutionHelperTest {

    @Test
    void limitedFallbackDoesNotOverrideFallbackRouteWithoutCurrentPlatformEvidence() {
        long resolved = VehicleRouteResolutionHelper.resolveCurrentRouteId(
                99L,
                List.of(
                        new TestStop(11L, 1001L, -1D, false),
                        new TestStop(22L, 1002L, -1D, false),
                        new TestStop(33L, 1003L, -1D, false)),
                false,
                9999L,
                0D);

        assertEquals(99L, resolved);
    }

    @Test
    void routeResolutionSkipsSwitchoverStopWhenChoosingDisplayRoute() {
        long resolved = VehicleRouteResolutionHelper.resolveCurrentRouteId(
                99L,
                List.of(
                        new TestStop(11L, 1001L, -1D, true),
                        new TestStop(22L, 1002L, -1D, false)),
                false,
                0L,
                0D);

        assertEquals(22L, resolved);
    }

    @Test
    void selectDisplayStopReturnsNullForLimitedFallbackWithoutEvidence() {
        TestStop displayStop = VehicleRouteResolutionHelper.selectDisplayStop(
                List.of(
                        new TestStop(11L, 1001L, -1D, false),
                        new TestStop(22L, 1002L, -1D, false)),
                false,
                9999L,
                0D);

        assertNull(displayStop);
    }

    private record TestStop(long routeId, long displayPlatformId, double displayDistance, boolean displayRouteSwitchover)
            implements VehicleRouteResolutionHelper.RouteStopView {
    }
}
