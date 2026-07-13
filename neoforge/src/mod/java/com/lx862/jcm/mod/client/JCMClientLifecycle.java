package com.lx862.jcm.mod.client;

import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.jcm.mod.scripting.vehicle.VehicleDataCache;
import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import net.minecraft.client.Minecraft;
public final class JCMClientLifecycle {
    private JCMClientLifecycle() {
    }

    public static void tickClient() {
        VehicleRuntimeBridge.tick();
        MTRContentScripting.tick();

        if (Minecraft.getInstance().level == null) {
            clearClientCaches();
        }
    }

    public static void clearClientCaches() {
        VehicleDataCache.clearData();
        com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache.clearData();
        VehicleRuntimeBridge.clear();
        MTRContentScripting.reset();
        VehicleScriptCatalog.invalidate();
    }
}
