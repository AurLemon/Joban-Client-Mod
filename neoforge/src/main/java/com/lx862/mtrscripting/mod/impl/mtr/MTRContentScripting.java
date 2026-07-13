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

    static {
        for(int i = 0; i < EXECUTOR_AMOUNT; i++) {
            scriptExecutors.add(Executors.newFixedThreadPool(1));
        }
    }

    private static ScriptManager scriptManager;

    /**
     * Called once when the mod entrypoint is invoked
     */
    public static void register() {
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

        MTRScriptingAPI.registerAddonVersion("mtr", mtrModVersion);
        registerDebugSource();
    }

    public static ScriptManager getScriptManager() {
        return scriptManager;
    }

    public static void tick() {
        int clearedInstance = scriptManager.getInstanceManager().clearDeadInstance();
        if(clearedInstance > 0 && ScriptConfigAccess.debugMode()) {
            MTRScriptingMod.LOGGER.info("[MTR Scripting via JCM] Removed {} dead MTR script instance", clearedInstance);
        }
    }

    public static List<ExecutorService> getScriptExecutors() {
        return new ArrayList<>(scriptExecutors);
    }

    public static void reset() {
        scriptManager.reset();
    }

    private static void registerDebugSource() {
        try {
            Class<?> overlayClass = Class.forName("com.lx862.mtrscripting.mod.gui.MTRScriptDebugOverlay");
            overlayClass.getMethod("registerDebugSource", String.class, ScriptManager.class).invoke(null, "MTR", scriptManager);
        } catch (ReflectiveOperationException ignored) {
        }
    }
}
