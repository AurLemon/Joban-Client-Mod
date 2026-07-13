package com.lx862.jcm.mod.scripting.vehicle;

public final class VehicleRuntimeBridgeTestAccess {
    private VehicleRuntimeBridgeTestAccess() {
    }

    public static void putStateForTest(VehicleRuntimeBridge.VehicleRuntimeState state) {
        try {
            java.lang.reflect.Field field = VehicleRuntimeBridge.class.getDeclaredField("runtimeStates");
            field.setAccessible(true);
            @SuppressWarnings("unchecked")
            java.util.Map<Long, VehicleRuntimeBridge.VehicleRuntimeState> runtimeStates =
                    (java.util.Map<Long, VehicleRuntimeBridge.VehicleRuntimeState>) field.get(null);
            runtimeStates.put(state.vehicleId(), state);
        } catch (ReflectiveOperationException exception) {
            throw new AssertionError(exception);
        }
    }
}
