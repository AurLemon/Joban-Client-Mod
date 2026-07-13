package com.lx862.jcm.mod.registry;

import com.lx862.jcm.mod.data.JCMServerStats;

public class Events {
    public static void register() {
        JCMRegistry.REGISTRY.eventRegistry.registerStartServerTick(JCMServerStats::incrementGameTick);
    }

    public static void registerClient() {
    }

    public static void onClientReloadResource() {
    }
}
