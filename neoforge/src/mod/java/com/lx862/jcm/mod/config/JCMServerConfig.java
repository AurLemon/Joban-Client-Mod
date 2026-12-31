package com.lx862.jcm.mod.config;

import net.neoforged.neoforge.common.ModConfigSpec;

public final class JCMServerConfig {
    private static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    private static final ModConfigSpec.BooleanValue DEBUG = BUILDER.define("debugMode", false);
    private static final ModConfigSpec.BooleanValue DISABLE_STOPS = BUILDER.define("disableScriptStopsFetching", false);
    private static final ModConfigSpec.BooleanValue DISABLE_DATA = BUILDER.define("disableScriptDataFetching", false);
    public static final ModConfigSpec SPEC = BUILDER.build();

    private JCMServerConfig() {}

    public static boolean disabled(boolean stops) {
        if (!(stops ? DISABLE_STOPS : DISABLE_DATA).get()) return false;
        if (DEBUG.get()) {
            org.slf4j.LoggerFactory.getLogger(JCMServerConfig.class)
                    .info("Ignoring disabled script request for {}", stops ? "stops" : "MTR data");
        }
        return true;
    }
}
