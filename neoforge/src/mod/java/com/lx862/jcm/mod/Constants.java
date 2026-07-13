package com.lx862.jcm.mod;

import net.minecraft.resources.ResourceLocation;

public final class Constants {
    public static final String MOD_ID = "jsblock";
    public static final String MOD_NAME = "Joban Client Mod";

    private Constants() {
    }

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
