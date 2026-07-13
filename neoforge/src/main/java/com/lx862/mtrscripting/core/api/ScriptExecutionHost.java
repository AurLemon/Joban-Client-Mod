package com.lx862.mtrscripting.core.api;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.lib.org.mozilla.javascript.Context;
import com.lx862.mtrscripting.lib.org.mozilla.javascript.Scriptable;
import org.apache.logging.log4j.Logger;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

@ApiInternal
public interface ScriptExecutionHost {
    MTRClassShutter getClassShutter();

    Logger getLogger();

    ExecutorService getDesignatedScriptExecutor();

    Future<?> submitScriptTask(ExecutorService executorService, Runnable runnable);

    void populateBuiltIns(String contextName, Context context, Scriptable scope);
}
