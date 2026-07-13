package com.lx862.jcm.entrypoint;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.JCM;
import com.lx862.jcm.mod.JCMClient;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;

@Mod(Constants.MOD_ID)
public class MainForge {
    public MainForge(ModContainer modContainer) {
        JCM.initialize();

        if (FMLEnvironment.dist == Dist.CLIENT) {
            ForgeConfig.registerConfig(modContainer);
            JCMClient.initialize();
        }

        NeoForge.EVENT_BUS.register(new MigrateMapping());
    }
}
