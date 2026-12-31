package com.lx862.mtrscripting.mod.impl.mtr.vehicle;

import java.util.BitSet;
import java.util.HashMap;
import java.util.Map;

/** The script pass runs before the car pass. Publish only the last completed pass. */
public final class VehicleVisibility {
    private static Map<Long, BitSet> previous = Map.of();
    private static Map<Long, BitSet> current = new HashMap<>();

    private VehicleVisibility() {}

    public static void beginFrame() {
        previous = current;
        current = new HashMap<>();
    }

    public static void mark(long vehicleId, int car) {
        current.computeIfAbsent(vehicleId, ignored -> new BitSet()).set(car);
    }

    static BitSet snapshot(long vehicleId) {
        BitSet cars = previous.get(vehicleId);
        return cars == null ? new BitSet() : (BitSet) cars.clone();
    }

    public static void clear() {
        previous = Map.of();
        current.clear();
    }
}
