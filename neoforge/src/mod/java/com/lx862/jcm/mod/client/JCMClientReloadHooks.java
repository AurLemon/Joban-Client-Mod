package com.lx862.jcm.mod.client;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.client.screen.PidsPresetCatalog;
import com.lx862.jcm.mod.scripting.vehicle.PidsRuntimeTextResolver;
import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.mtrscripting.mod.resource.MTRContentResourceManager;
import com.lx862.jcm.mod.scripting.vehicle.VehicleDataCache;
import java.util.List;
import net.minecraft.core.BlockPos;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class JCMClientReloadHooks {
    private static final Logger LOGGER = LoggerFactory.getLogger(Constants.MOD_NAME);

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
        logScriptingReloadSummary();
    }

    private static void logScriptingReloadSummary() {
        LOGGER.info(
                "JCM client scripting reload summary: vehicleScripts={}, eyecandyScripts={}, vehicleMappings={}, eyecandyMappings={}",
                MTRContentResourceManager.getVehicleScriptCount(),
                MTRContentResourceManager.getEyecandyScriptCount(),
                MTRContentResourceManager.getVehicleScriptMappingCount(),
                MTRContentResourceManager.getEyecandyScriptMappingCount());

        String expectedVehicleScriptId = getSmokeConfig("JCM_CLIENT_SMOKE_EXPECT_VEHICLE_SCRIPT_ID");
        if (expectedVehicleScriptId != null && !expectedVehicleScriptId.isBlank()) {
            LOGGER.info(
                    "JCM client smoke vehicle script check: id={}, loaded={}",
                    expectedVehicleScriptId,
                    MTRContentResourceManager.hasVehicleScript(expectedVehicleScriptId));
        }

        String expectedVehicleId = getSmokeConfig("JCM_CLIENT_SMOKE_EXPECT_VEHICLE_ID");
        if (expectedVehicleId != null && !expectedVehicleId.isBlank()) {
            String mappedScriptId = VehicleScriptCatalog.getVehicleScriptEntryId(expectedVehicleId);
            LOGGER.info(
                    "JCM client smoke vehicle mapping check: vehicleId={}, scriptId={}, scriptLoaded={}",
                    expectedVehicleId,
                    mappedScriptId,
                    MTRContentResourceManager.hasVehicleScript(mappedScriptId));
        }

        String expectedPidsRuntimeText = getSmokeConfig("JCM_CLIENT_SMOKE_EXPECT_PIDS_RUNTIME_TEXT");
        if (expectedPidsRuntimeText != null && !expectedPidsRuntimeText.isBlank()) {
            LOGGER.info(
                    "JCM client smoke pids runtime check: resolved={}",
                    resolveSmokePidsRuntimeText());
        }
    }

    private static String resolveSmokePidsRuntimeText() {
        return PidsRuntimeTextResolver.resolve(
                "{vehicle_station}|{vehicle_route_id}|{vehicle_destination}",
                new org.mtr.core.data.Position(BlockPos.ZERO.getX(), BlockPos.ZERO.getY(), BlockPos.ZERO.getZ()),
                new LongAVLTreeSet(new long[] {345L}),
                0L,
                false,
                false,
                0,
                List.of(new VehicleRuntimeBridge.VehicleRuntimeState(
                        99L,
                        77L,
                        12L,
                        345L,
                        0D,
                        false,
                        false,
                        1D,
                        1D,
                        20D,
                        2,
                        8,
                        16.25D,
                        true,
                        false,
                        2,
                        2,
                        true,
                        List.of(
                                new VehicleRuntimeBridge.VehicleRuntimeStop(
                                        12L,
                                        200L,
                                        345L,
                                        "Central",
                                        "Airport",
                                        "Express",
                                        1200D,
                                        false,
                                        false),
                                new VehicleRuntimeBridge.VehicleRuntimeStop(
                                        12L,
                                        201L,
                                        346L,
                                        "Harbor",
                                        "Depot",
                                        "",
                                        1800D,
                                        false,
                                        false)))));
    }

    private static String getSmokeConfig(String key) {
        String propertyValue = System.getProperty(key);
        if (propertyValue != null && !propertyValue.isBlank()) {
            return propertyValue;
        }
        return System.getenv(key);
    }
}
