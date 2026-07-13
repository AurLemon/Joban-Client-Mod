package com.lx862.mtrscripting.mod.impl.mtr.vehicle;

import java.util.List;
import java.util.function.BiConsumer;

final class VehicleStopRouteSwitchoverHelper {

    private VehicleStopRouteSwitchoverHelper() {
    }

    static <T> void appendStopWithRouteSwitchover(
            List<T> allStops,
            T stop,
            long lastPlatformId,
            long currentPlatformId,
            BiConsumer<T, T> switchoverMarker) {
        if (lastPlatformId == currentPlatformId && !allStops.isEmpty()) {
            T previousStop = allStops.get(allStops.size() - 1);
            switchoverMarker.accept(previousStop, stop);
            return;
        }

        allStops.add(stop);
    }
}
