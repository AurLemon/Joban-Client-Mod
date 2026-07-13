package com.lx862.jcm.mod.networking;

import java.util.function.Consumer;

public final class NeoForgeNetworkingTestAccess {
    private NeoForgeNetworkingTestAccess() {
    }

    public static void setServerSender(Consumer<Object> sender) {
        NeoForgeNetworking.setServerSenderForTest(sender::accept);
    }

    public static void resetServerSender() {
        NeoForgeNetworking.resetServerSenderForTest();
    }
}
