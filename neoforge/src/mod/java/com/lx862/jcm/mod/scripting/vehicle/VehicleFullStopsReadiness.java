package com.lx862.jcm.mod.scripting.vehicle;

final class VehicleFullStopsReadiness {
    private boolean ready;

    VehicleFullStopsReadiness(boolean ready) {
        this.ready = ready;
    }

    void require(boolean condition) {
        ready &= condition;
    }

    boolean isReady() {
        return ready;
    }
}
