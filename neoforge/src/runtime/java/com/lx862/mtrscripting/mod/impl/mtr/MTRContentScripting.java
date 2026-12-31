package com.lx862.mtrscripting.mod.impl.mtr;

import com.lx862.mtrscripting.core.ScriptManager;
import com.lx862.mtrscripting.core.api.ScriptAddonRegistrar;
import com.lx862.mtrscripting.core.api.ClassRule;
import com.lx862.mtrscripting.core.api.ScriptConfigAccess;
import com.lx862.mtrscripting.core.api.MTRScriptingAPI;
import com.lx862.mtrscripting.mod.MTRScriptingMod;
import org.mtr.Keys;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MTRContentScripting {
    private static final int EXECUTOR_AMOUNT = 4;
    private static final List<ExecutorService> scriptExecutors = new ArrayList<>();
    private static Boolean runtimeAvailable;
    private static boolean runtimeUnavailableWarningLogged;

    static {
        for(int i = 0; i < EXECUTOR_AMOUNT; i++) {
            scriptExecutors.add(Executors.newSingleThreadExecutor(Thread.ofPlatform().daemon().name("JCM Script " + i).factory()));
        }
    }

    private static ScriptManager scriptManager;

    /**
     * Called once when the mod entrypoint is invoked
     */
    public static void register() {
        if (scriptManager != null) {
            return;
        }
        if (!isRuntimeAvailable()) {
            if (!runtimeUnavailableWarningLogged) {
                MTRScriptingMod.LOGGER.warn("[MTR Scripting via JCM] Rhino runtime is unavailable; vehicle scripting remains disabled in this run.");
                runtimeUnavailableWarningLogged = true;
            }
            return;
        }
        scriptManager = new ScriptManager(MTRScriptingMod.LOGGER, scriptExecutors);
        scriptManager.getClassShutter().setEnabled(!ScriptConfigAccess.scriptRestrictionsDisabled());

        String mtrModVersion = null;
        try {
            mtrModVersion = (String) Keys.class.getField("MOD_VERSION").get(null);
        } catch (ReflectiveOperationException ignored) {
        }

        scriptManager.getClassShutter().allowClass(ClassRule.parse("org.mtr.*"));
        scriptManager.getClassShutter().allowClass(ClassRule.parse("com.lx862.mtrscripting.core.api.ScriptResourceFacade"));
        scriptManager.getClassShutter().allowClass(ClassRule.parse("com.lx862.mtrscripting.core.api.ScriptExecutionTimer"));
        scriptManager.getClassShutter().allowClass(ClassRule.parse("com.lx862.mtrscripting.mod.impl.mtr.*"));

        scriptManager.parseScriptEvent.register((contextName, context, scriptable) -> ScriptAddonRegistrar.registerMtrBindings(scriptable));

        scriptManager.getClassShutter().allowClass(ClassRule.parse("net.minecraft.resources.ResourceLocation"));
        for (String type : List.of("PIDSComponent", "PIDSWrapper", "PIDSScriptContext", "PIDSDrawCall", "TextWrapper", "TextureWrapper")) {
            scriptManager.getClassShutter().allowClass(ClassRule.parse("com.lx862.jcm.mod.scripting.pids." + type));
        }
        scriptManager.parseScriptEvent.register((name, context, scope) -> {
            if ("pids".equals(name)) ScriptAddonRegistrar.registerPidsBindings(scope);
        });

        MTRScriptingAPI.registerAddonVersion("mtr", mtrModVersion);
    }

    public static ScriptManager getScriptManager() {
        ensureRegistered();
        return scriptManager;
    }

    public static void tick() {
        ensureRegistered();
        if (scriptManager == null) {
            return;
        }
        int clearedInstance = scriptManager.getInstanceManager().clearDeadInstance();
        if(clearedInstance > 0 && ScriptConfigAccess.debugMode()) {
            MTRScriptingMod.LOGGER.info("[MTR Scripting via JCM] Removed {} dead MTR script instance", clearedInstance);
        }
    }

    public static List<ExecutorService> getScriptExecutors() {
        return new ArrayList<>(scriptExecutors);
    }

    public static void reset() {
        ensureRegistered();
        if (scriptManager != null) {
            scriptManager.reset();
        }
    }

    private static void ensureRegistered() {
        if (scriptManager == null) {
            register();
        }
    }

    public static boolean isReady() {
        ensureRegistered();
        return scriptManager != null;
    }

    private static boolean isRuntimeAvailable() {
        if (runtimeAvailable != null) {
            return runtimeAvailable;
        }
        try {
            Class.forName("com.lx862.mtrscripting.lib.org.mozilla.javascript.ClassShutter");
            runtimeAvailable = true;
        } catch (ClassNotFoundException ignored) {
            runtimeAvailable = false;
        }
        return runtimeAvailable;
    }
}
