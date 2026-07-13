package com.lx862.jcm.mod.scripting.vehicle;

import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import java.util.List;

final class VehicleRuntimeStopAssembler {

    private VehicleRuntimeStopAssembler() {
    }

    static VehicleDataCache.FullStop appendRuntimeStop(
            List<VehicleDataCache.FullStop> allStops,
            VehicleDataCache.FullStop previousRuntimeStop,
            SimplifiedStopData previousSimplifiedStop,
            VehicleDataCache.FullStop nextStop) {
        boolean routeSwitchover = previousRuntimeStop != null
                && previousSimplifiedStop != null
                && previousSimplifiedStop.routeSwitchover;

        if (routeSwitchover) {
            previousRuntimeStop.roundUpRoute = nextStop;
            previousRuntimeStop.reverseAtPlatform = true;
            previousRuntimeStop.isRouteSwitchoverStop = true;
            return previousRuntimeStop;
        }

        allStops.add(nextStop);
        return nextStop;
    }
}
