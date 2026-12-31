package com.lx862.mtrscripting.core;

import com.lx862.mtrscripting.core.api.ScriptExecutionHost;
import com.lx862.mtrscripting.core.api.MTRClassShutter;
import com.lx862.mtrscripting.core.api.ScriptResourceFacade;
import com.lx862.mtrscripting.core.primitive.ParsedScript;
import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.primitive.ScriptContent;
import com.lx862.mtrscripting.lib.org.mozilla.javascript.*;
import com.lx862.mtrscripting.mod.MTRScriptingMod;
import org.apache.logging.log4j.Logger;
import org.apache.logging.log4j.util.TriConsumer;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Future;
import java.util.function.Consumer;

@ApiInternal
public class ScriptManager implements ScriptExecutionHost {
    private final MTRClassShutter classShutter;
    private final ScriptInstanceManager instanceManager;
    private final List<ExecutorService> scriptExecutors;
    private final Logger logger;
    private final Object backgroundWorker;
    private int scriptExecutorCounter = 0;

    public final ParseScriptEvent<TriConsumer<String, Context, Scriptable>> parseScriptEvent = new ParseScriptEvent<>();
    public final ParseScriptEvent<Consumer<ParsedScript>> finishParseScriptEvent = new ParseScriptEvent<>();

    /**
     * Create a new script manager
     * @param logger - The logger which scripts will use for logging.
     * @param scriptExecutors - A list of ExecutorService in which scripts can execute.
     */
    public ScriptManager(Logger logger, List<ExecutorService> scriptExecutors) {
        if(scriptExecutors == null || scriptExecutors.isEmpty()) throw new IllegalArgumentException("At least 1 script executors must be passed to ScriptManager!");
        ScriptResourceFacade.initMinecraftParticleData();
        this.scriptExecutors = scriptExecutors;
        this.instanceManager = new ScriptInstanceManager();
        this.classShutter = new MTRClassShutter();
        this.backgroundWorker = ScriptResourceFacade.newBackgroundWorker();
        this.logger = logger;
        parseScriptEvent.register(this::addBuiltInTypes);
    }

    public ScriptInstanceManager getInstanceManager() {
        return this.instanceManager;
    }

    /**
     * Obtain the class shutter, this could be used to explicitly allow/deny java package/class accesses for scripts.
     */
    public MTRClassShutter getClassShutter() {
        return this.classShutter;
    }

    public ParsedScript parseScript(String displayName, String contextName, List<ScriptContent> scripts) {
        try {
            ParsedScript parsedScript = new ParsedScript(this, displayName, contextName, scripts);
            finishParseScriptEvent.invoke(e -> e.accept(parsedScript));
            return parsedScript;
        } catch (NoSuchMethodException e) {
            MTRScriptingMod.LOGGER.error("[JCM Scripting] Fatal error: Cannot find required java method to add to script!", e);
            return null;
        }
    }

    public ExecutorService getDesignatedScriptExecutor() {
        ExecutorService executor = scriptExecutors.get(scriptExecutorCounter);
        scriptExecutorCounter = (scriptExecutorCounter + 1) % scriptExecutors.size();
        return executor;
    }

    public Logger getLogger() {
        return this.logger;
    }

    /** Clear all script instances<br>
     * This should be called on resource reload */
    public void reset() {
        instanceManager.reset();
        ScriptResourceFacade.resetBackgroundWorker(backgroundWorker);
    }

    /** Submit a task to the script thread executor */
    public Future<?> submitScriptTask(ExecutorService executorService, Runnable runnable) {
        return executorService.submit(runnable);
    }

    @Override
    public void populateBuiltIns(String contextName, Context cx, Scriptable scope) {
        parseScriptEvent.invoke(e -> e.accept(contextName, cx, scope));
    }

    /**
     * Expose basic methods/classes to provide a useful environment for script developer
     */
    private void addBuiltInTypes(String contextName, Context cx, Scriptable scope) throws RuntimeException {
        try {
            scope.put("include", scope, new NativeJavaMethod(com.lx862.mtrscripting.core.util.ScriptResourceUtil.class.getMethod("includeScript", Object.class), "includeScript"));
            scope.put("print", scope, new NativeJavaMethod(com.lx862.mtrscripting.core.util.ScriptResourceUtil.class.getMethod("print", Object[].class), "print"));
            scope.put("Resources", scope, new NativeJavaClass(scope, com.lx862.mtrscripting.core.util.ScriptResourceUtil.class));
            addNativeJavaClass(scope, "GraphicsTexture", "com.lx862.mtrscripting.core.util.GraphicsTexture");
            scope.put("console", scope, new NativeJavaObject(scope, ScriptResourceFacade.newConsole(), com.lx862.mtrscripting.lib.org.mozilla.javascript.lc.type.TypeInfo.OBJECT));
            scope.put("BackgroundWorker", scope, new NativeJavaObject(scope, backgroundWorker, com.lx862.mtrscripting.lib.org.mozilla.javascript.lc.type.TypeInfo.OBJECT));

            addNativeJavaClass(scope, "StateTracker", "com.lx862.mtrscripting.core.util.StateTrackerJS");
            addNativeJavaClass(scope, "CycleTracker", "com.lx862.mtrscripting.core.util.CycleTrackerJS");
            addNativeJavaClass(scope, "RateLimit", "com.lx862.mtrscripting.core.util.RateLimitJS");
            addNativeJavaClass(scope, "Networking", "com.lx862.mtrscripting.core.util.NetworkingJS");
            addNativeJavaClass(scope, "Files", "com.lx862.mtrscripting.core.util.FilesJS");

            addNativeJavaClass(scope, "Matrices", "com.lx862.mtrscripting.core.util.Matrices");
            addNativeJavaClass(scope, "Vector3f", "com.lx862.mtrscripting.core.util.ScriptVector3f");
            addNativeJavaClass(scope, "VoxelShape", "com.lx862.mtrscripting.core.integration.VoxelShapeWrapper");
            addNativeJavaClass(scope, "VanillaText", "com.lx862.mtrscripting.core.integration.VanillaTextWrapper");
            addNativeJavaClass(scope, "MinecraftClient", "com.lx862.mtrscripting.core.integration.MinecraftClientWrapper");
            addNativeJavaClass(scope, "TickableSoundInstance", "com.lx862.mtrscripting.core.util.sound.TickableSoundInstanceJS");

            addNativeJavaClass(scope, "ModelDrawCall", "com.lx862.mtrscripting.core.util.render.ModelDrawCall");
            addNativeJavaClass(scope, "QuadDrawCall", "com.lx862.mtrscripting.core.util.render.QuadDrawCall");
            addNativeJavaClass(scope, "ModelManager", "com.lx862.mtrscripting.core.util.model.ModelManagerJS");
            addNativeJavaClass(scope, "RawModel", "com.lx862.mtrscripting.core.util.model.RawModelJS");
            addNativeJavaClass(scope, "RawMeshBuilder", "com.lx862.mtrscripting.core.util.model.RawMeshBuilderJS");
            addNativeJavaClass(scope, "DynamicModelHolder", "com.lx862.mtrscripting.core.util.model.DynamicModelHolderJS");
        } catch (NoSuchMethodException e) {
            throw new RuntimeException(e);
        }
    }

    private void addNativeJavaClass(Scriptable scope, String bindingName, String className) {
        Class<?> clazz = ScriptResourceFacade.loadClass(className);
        if (clazz != null) {
            scope.put(bindingName, scope, new NativeJavaClass(scope, clazz));
        }
    }

    public static class ParseScriptEvent<T> {
        private final List<T> callbackQueue;

        private ParseScriptEvent() {
            this.callbackQueue = new ArrayList<>();
        }

        public void register(T callback) {
            this.callbackQueue.add(callback);
        }

        public void invoke(Consumer<T> callback) {
            this.callbackQueue.forEach(callback);
        }
    }
}
