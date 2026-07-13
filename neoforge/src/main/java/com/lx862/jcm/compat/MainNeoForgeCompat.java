package com.lx862.jcm.compat;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.registry.JCMRegistry;
import com.lx862.jcm.mod.registry.JCMRegistryClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Constants.MOD_ID)
public final class MainNeoForgeCompat {
    private static final Logger LOGGER = LoggerFactory.getLogger(Constants.MOD_NAME);

    public MainNeoForgeCompat() {
        JCMRegistry.register();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            JCMRegistryClient.register();
        }

        LOGGER.info("{} NeoForge main compatibility bootstrap initialized", Constants.MOD_NAME);
    }
}
