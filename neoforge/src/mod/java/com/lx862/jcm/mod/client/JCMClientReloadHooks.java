package com.lx862.jcm.mod.client;

import com.lx862.jcm.mod.client.screen.PidsPresetCatalog;
import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.mtrscripting.mod.resource.MTRContentResourceManager;
import com.lx862.jcm.mod.scripting.vehicle.VehicleDataCache;

public final class JCMClientReloadHooks {
    private JCMClientReloadHooks() {
    }

    public static void reloadClientResources() {
        PidsPresetCatalog.invalidate();
        reloadMtrScripts();
    }

    public static void reloadMtrScripts() {
        VehicleDataCache.clearData();
        com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache.clearData();
        VehicleRuntimeBridge.clear();
        if (MTRContentScripting.isReady()) {
            MTRContentScripting.reset();
            MTRContentResourceManager.reload();
        }
        VehicleScriptCatalog.invalidate();
        VehicleScriptCatalog.reload();
    }
}
