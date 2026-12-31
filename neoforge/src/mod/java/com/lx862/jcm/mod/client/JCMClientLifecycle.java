package com.lx862.jcm.mod.client;

import com.lx862.jcm.mod.client.debug.JcmDebugLog;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.jcm.mod.scripting.vehicle.VehicleDataCache;
import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import net.minecraft.client.Minecraft;

public final class JCMClientLifecycle {
    private static net.minecraft.client.multiplayer.ClientLevel activeLevel;

    private JCMClientLifecycle() {
    }

    public static void tickClient() {
        var level = isWorldReady() ? Minecraft.getInstance().level : null;
        if (activeLevel != level) {
            if (activeLevel != null) clearClientCaches();
            activeLevel = level;
        }
        if (level == null) return;
        com.lx862.jcm.mod.scripting.pids.PIDSScripts.tick();
        com.lx862.mtrscripting.mod.gui.MTRScriptDebugOverlay.tick();
        VehicleRuntimeBridge.tick();
        com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache.tick();
        MTRContentScripting.tick();
    }

    public static void handleClientDisconnect() {
        if (activeLevel != null) {
            activeLevel = null;
            clearClientCaches();
        }
    }

    private static boolean isWorldReady() {
        Minecraft minecraft = Minecraft.getInstance();
        return minecraft.level != null && minecraft.player != null && minecraft.getConnection() != null;
    }

    public static void clearClientCaches() {
        JcmDebugLog.resetRateLimit();
        JcmDebugLog.log("client", "Clearing client caches and runtime state");
        VehicleDataCache.clearData();
        com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache.clearData();
        VehicleRuntimeBridge.clear();
        com.lx862.jcm.mod.scripting.pids.PIDSScripts.clear();
        MTRContentScripting.reset();
        VehicleScriptCatalog.invalidate();
    }
}
