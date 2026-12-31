package com.lx862.jcm.entrypoint;

import com.lx862.mtrscripting.mod.MTRScriptingMod;
import com.lx862.jcm.mod.client.JCMClientLifecycle;
import com.lx862.jcm.mod.client.JCMClientScreens;
import com.lx862.jcm.mod.client.JCMClientReloadHooks;
import com.lx862.jcm.mod.config.JCMClientConfig;
import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import org.mtr.neoforge.MainEventBusClient;
import org.mtr.neoforge.ModEventBusClient;

@Mod(value = "jsblock", dist = Dist.CLIENT)
public final class MainNeoForgeClient {
    private static final Logger LOGGER = LoggerFactory.getLogger("Joban Client Mod");

    public MainNeoForgeClient(IEventBus modEventBus, net.neoforged.fml.ModContainer container) {
        JCMClientConfig.init();
        modEventBus.addListener(com.lx862.mtrscripting.mod.gui.MTRScriptDebugOverlay::registerKeys);
        net.neoforged.neoforge.common.NeoForge.EVENT_BUS.addListener(com.lx862.mtrscripting.mod.gui.MTRScriptDebugOverlay::render);
        container.registerExtensionPoint(net.neoforged.neoforge.client.gui.IConfigScreenFactory.class,
                (mod, parent) -> new com.lx862.jcm.mod.client.screen.ClientConfigScreen(parent));
        NeoForgeNetworking.registerClient();
        JCMClientScreens.register();
        MTRScriptingMod.init();
        MainEventBusClient.endClientTickRunnable = chain(MainEventBusClient.endClientTickRunnable, JCMClientLifecycle::tickClient);
        MainEventBusClient.clientDisconnectRunnable = chain(MainEventBusClient.clientDisconnectRunnable, JCMClientLifecycle::handleClientDisconnect);
        ModEventBusClient.resourceReloadRunnable = chain(ModEventBusClient.resourceReloadRunnable, JCMClientReloadHooks::reloadClientResources);
        LOGGER.info("Joban Client Mod NeoForge client initialized");
    }

    private static Runnable chain(Runnable existing, Runnable next) {
        return existing == null ? next : () -> {
            existing.run();
            next.run();
        };
    }
}
