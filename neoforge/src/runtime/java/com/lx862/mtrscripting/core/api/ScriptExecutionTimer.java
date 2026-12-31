package com.lx862.mtrscripting.core.api;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.primitive.ScriptInstance;

@ApiInternal
public class ScriptExecutionTimer {

    private double timeElapsedForScript = 0;
    private double frameDeltaForScript = 0;

    @ApiInternal
    public static void update(double elapsed) {
        com.lx862.mtrscripting.core.util.TimingJS.update(elapsed);
    }

    @ApiInternal
    public void prepareForScript(ScriptInstance<?> scriptInstance) {
        double totalRunningTime = globalElapsed();
        timeElapsedForScript = totalRunningTime;
        frameDeltaForScript = totalRunningTime - scriptInstance.lastExecuteTime;
        scriptInstance.lastExecuteTime = timeElapsedForScript;
    }

    public static double globalElapsed() {
        return com.lx862.mtrscripting.core.util.TimingJS.globalElapsed();
    }

    public double elapsed() {
        return timeElapsedForScript;
    }

    public double delta() {
        return frameDeltaForScript;
    }

    public static long currentTimeMillis() {
        return System.currentTimeMillis();
    }

    public static long nanoTime() {
        return System.nanoTime();
    }
}
