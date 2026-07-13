package com.lx862.mtrscripting.core.api;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.primitive.ScriptInstance;
import net.minecraft.client.Minecraft;

@ApiInternal
public class ScriptExecutionTimer {
    private static double totalRunningTime = 0;
    private double timeElapsedForScript = 0;
    private double frameDeltaForScript = 0;

    @ApiInternal
    public static void update(double elapsed) {
        totalRunningTime += Minecraft.getInstance().isPaused() ? 0 : elapsed / 1000.0;
    }

    @ApiInternal
    public void prepareForScript(ScriptInstance<?> scriptInstance) {
        timeElapsedForScript = totalRunningTime;
        frameDeltaForScript = totalRunningTime - scriptInstance.lastExecuteTime;
        scriptInstance.lastExecuteTime = timeElapsedForScript;
    }

    public static double globalElapsed() {
        return totalRunningTime;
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
