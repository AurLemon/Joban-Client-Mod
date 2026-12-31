package com.lx862.mtrscripting.mod.impl.mtr.util;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.annotation.ValueNullable;
import com.lx862.mtrscripting.core.util.StateTrackerJS;

public class ScriptEvent<T> {
    private final StateTrackerJS stateTracker = new StateTrackerJS();

    @ApiInternal
    public ScriptEvent() {
    }

    @ApiInternal
    public synchronized void trigger(T object) {
        stateTracker.setState(object);
    }

    public synchronized boolean occurred() {
        return stateTracker.stateNowFirst() && stateTracker.stateNow() != null;
    }

    public synchronized @ValueNullable T detail() {
        return (T)stateTracker.stateNow();
    }

    @ApiInternal
    public synchronized void reset() {
        stateTracker.setState(null);
    }
}
