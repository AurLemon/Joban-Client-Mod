package com.lx862.mtrscripting.core.primitive;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.api.ScriptExecutionHost;
import com.lx862.mtrscripting.core.api.ScriptExecutionTimer;
import com.lx862.mtrscripting.core.api.ScriptParseBridge;
import com.lx862.mtrscripting.core.api.ScriptRuntimeHandle;
import com.lx862.mtrscripting.lib.org.mozilla.javascript.*;
import net.minecraft.resources.ResourceLocation;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;

/**
 * Represent a script which has been parsed/executed and ready for functions to be invoked.
 */
@ApiInternal
public class ParsedScript implements ScriptRuntimeHandle {
    private static final int SCRIPT_RESET_TIME = 4000;

    private final String displayName;
    private final ScriptExecutionHost scriptManager;
    private final List<Function> createFunctions;
    private final List<Function> renderFunctions;
    private final List<Function> disposeFunctions;
    private final Scriptable scope;
    private final ScriptExecutionTimer timing;
    private final ExecutorService executorService;
    private final List<ScriptContent> scriptContents;
    private volatile Exception capturedScriptException = null;
    private volatile long lastFailedTime = -1;

    public ParsedScript(ScriptExecutionHost scriptManager, String displayName, String contextName, List<ScriptContent> scriptContents) throws NoSuchMethodException {
        this.displayName = displayName;
        this.scriptManager = scriptManager;
        this.scriptContents = scriptContents;
        this.timing = new ScriptExecutionTimer();
        this.createFunctions = new ArrayList<>();
        this.renderFunctions = new ArrayList<>();
        this.disposeFunctions = new ArrayList<>();
        this.executorService = scriptManager.getDesignatedScriptExecutor();

        try {
            Context cx = Context.enter();
            cx.setLanguageVersion(Context.VERSION_ES6);
            cx.setClassShutter(scriptManager.getClassShutter());
            scope = new ImporterTopLevel(cx);

            /* Init global variables */
            ScriptParseBridge.beginParseScript(cx, scope);

            scriptManager.populateBuiltIns(contextName, cx, scope);
            cx.evaluateString(scope, "\"use strict\";", "", 1, null);
            scope.put("Timing", scope, new NativeJavaObject(scope, timing, com.lx862.mtrscripting.lib.org.mozilla.javascript.lc.type.TypeInfo.OBJECT));

            for(ScriptContent scriptEntry : scriptContents) {
                final ResourceLocation scriptLocation = scriptEntry.location();
                final String scriptContent = scriptEntry.content();

                ScriptParseBridge.executeScript(cx, scope, scriptLocation, scriptContent);

                tryAndAddFunction("create", scope, createFunctions);
                tryAndAddFunction("render", scope, renderFunctions);
                tryAndAddFunction("dispose", scope, disposeFunctions);

                if(isScriptDebugModeEnabled()) {
                    scriptManager.getLogger().info("[JCM Scripting] Loaded script: {}:{}", scriptLocation.getNamespace(), scriptLocation.getPath());
                }
            }
        } finally {
            ScriptParseBridge.finishParseScript();
            Context.exit();
        }
    }

    /**
     * @return Whether we are currently in the cooldown period after an errored script execution, and script shouldn't be executed.
     */
    public boolean duringFailCooldown() {
        return lastFailedTime != -1 && System.currentTimeMillis() - lastFailedTime <= SCRIPT_RESET_TIME;
    }

    /** Returns the exception occurred during the last failed script execution. Use in combination with {@link ParsedScript#duringFailCooldown()} to ensure the exception is still relevant. */
    public Exception getCapturedScriptException() {
        return capturedScriptException;
    }

    public String getDisplayName() {
        return this.displayName;
    }

    public Scriptable getScope() {
        return scope;
    }

    public List<ScriptContent> getScriptContents() {
        return this.scriptContents;
    }

    public Future<?> invokeCreateFunctions(ScriptInstance<?> instance, Runnable finishCallback) {
        return invokeFunctions(instance, createFunctions, finishCallback);
    }

    public void invokeRenderFunctions(ScriptInstance<?> instance, Runnable finishCallback) {
        if(instance.shouldInvalidate() || instance.scriptTask != null && !instance.scriptTask.isDone()) {
            return;
        }
        if(instance.isCreateFunctionInvoked()) {
            instance.scriptTask = invokeFunctions(instance, renderFunctions, finishCallback);
        } else {
            instance.scriptTask = invokeCreateFunctions(instance, finishCallback);
            if (instance.scriptTask != null) instance.setCreateFunctionInvoked();
        }
    }

    public void invokeDisposeFunctions(ScriptInstance<?> instance, Runnable finishCallback) {
        invokeFunctions(instance, disposeFunctions, finishCallback);
    }

    public Future<?> invokeFunctions(ScriptInstance<?> scriptInstance, List<Function> functions, Runnable finishExecutionCallback) {
        boolean disposing = functions == disposeFunctions;
        if (!disposing && duringFailCooldown()) {
            return null;
        }

        var wrapper = scriptInstance.getWrapperObject();
        return scriptManager.submitScriptTask(executorService, () -> {
            if (!disposing && duringFailCooldown()) return;

            timing.prepareForScript(scriptInstance);
            try {
                Scriptable scope = getScope();
                Context cx = Context.enter();
                cx.setLanguageVersion(Context.VERSION_ES6);
                cx.setClassShutter(scriptManager.getClassShutter());
                long startTime = System.nanoTime();
                for(Function func : functions) {
                    func.call(cx, scope, scope, new Object[] {
                        scriptInstance.getContextObject(),
                        scriptInstance.getOrCreateStateObject(cx, scope),
                        wrapper
                    });
                }
                scriptInstance.setLastExecutionDurationMs(System.nanoTime() - startTime);
            } catch (Exception e) {
                scriptManager.getLogger().error("[MTR Scripting via JCM] Error executing script {}!", displayName, e);
                capturedScriptException = e;
                lastFailedTime = System.currentTimeMillis();
            } finally {
                Context.exit();
            }

            if(finishExecutionCallback != null) {
                try {
                    finishExecutionCallback.run();
                } catch (Exception e) {
                    scriptManager.getLogger().fatal("[MTR Scripting via JCM] Internal error during finalization work after script execution, this is a bug!", e);
                }
            }
        });
    }

    private void tryAndAddFunction(String name, Scriptable scope, List<Function> listToAdd) {
        Object func = scope.get(name, scope);
        if(func != Scriptable.NOT_FOUND) {
            if(func instanceof Function) {
                listToAdd.add((Function)func);
            }
            scope.delete(name);
        }
    }

    private boolean isScriptDebugModeEnabled() {
        try {
            Class<?> configClass = Class.forName("com.lx862.jcm.mod.config.JCMClientConfig");
            Field instanceField = configClass.getField("INSTANCE");
            Object instance = instanceField.get(null);
            Object scripting = configClass.getField("scripting").get(instance);
            Object scriptDebugMode = scripting.getClass().getField("scriptDebugMode").get(scripting);
            Method valueMethod = scriptDebugMode.getClass().getMethod("value");
            Object value = valueMethod.invoke(scriptDebugMode);
            return value instanceof Boolean bool && bool;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
