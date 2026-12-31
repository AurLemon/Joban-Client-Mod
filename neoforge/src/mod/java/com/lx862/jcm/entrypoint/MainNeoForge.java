package com.lx862.jcm.entrypoint;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.gametest.JCMGameTests;
import com.lx862.jcm.mod.registry.JCMBlockEntities;
import com.lx862.jcm.mod.registry.JCMBlocks;
import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.registry.JCMCreativeTabs;
import com.lx862.jcm.mod.registry.JCMItems;
import com.lx862.jcm.mod.server.JCMSmokeServerHooks;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod(Constants.MOD_ID)
public final class MainNeoForge {
    private static final Logger LOGGER = LoggerFactory.getLogger(Constants.MOD_NAME);

    public MainNeoForge(IEventBus modEventBus, net.neoforged.fml.ModContainer container) {
        container.registerConfig(net.neoforged.fml.config.ModConfig.Type.COMMON,
                com.lx862.jcm.mod.config.JCMServerConfig.SPEC, "jsblock/server.toml");
        JCMBlocks.register(modEventBus);
        JCMItems.register(modEventBus);
        JCMBlockEntities.register(modEventBus);
        JCMCreativeTabs.register(modEventBus);
        modEventBus.register(NeoForgeNetworking.class);
        NeoForge.EVENT_BUS.addListener((net.neoforged.neoforge.event.server.ServerStoppedEvent event) -> {
            com.lx862.jcm.mod.block.FareSaverBlock.clearServerState();
            com.lx862.jcm.mod.block.SubsidyMachineBlock.clearServerState();
        });
        modEventBus.register(JCMGameTests.class);
        NeoForge.EVENT_BUS.addListener(JCMSmokeServerHooks::onServerStarting);
        NeoForge.EVENT_BUS.addListener(JCMSmokeServerHooks::onServerStarted);
        NeoForge.EVENT_BUS.addListener(JCMSmokeServerHooks::onServerTickPost);
        LOGGER.info("{} NeoForge initialized", Constants.MOD_NAME);
    }
}
