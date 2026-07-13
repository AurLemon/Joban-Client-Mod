package com.lx862.mtrscripting.core.api;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.primitive.ScriptInstance;

@ApiInternal
public interface ScriptRuntimeHandle {
    String getDisplayName();

    boolean duringFailCooldown();

    Exception getCapturedScriptException();

    void invokeRenderFunctions(ScriptInstance<?> instance, Runnable finishCallback);

    void invokeDisposeFunctions(ScriptInstance<?> instance, Runnable finishCallback);
}
