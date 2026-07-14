package com.lx862.jcm.mod.client;

import com.lx862.jcm.mod.client.debug.JcmDebugLog;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.jcm.mod.scripting.vehicle.VehicleDataCache;
import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import net.minecraft.client.Minecraft;

public final class JCMClientLifecycle {
    private static boolean worldReady;

    private JCMClientLifecycle() {
    }

    public static void tickClient() {
        if (!isWorldReady()) {
            if (worldReady) {
                worldReady = false;
                clearClientCaches();
            }
            return;
        }

        worldReady = true;
        VehicleRuntimeBridge.tick();
        MTRContentScripting.tick();
    }

    public static void handleClientDisconnect() {
        if (worldReady) {
            worldReady = false;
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
        MTRContentScripting.reset();
        VehicleScriptCatalog.invalidate();
    }
}
