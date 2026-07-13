package com.lx862.mtrscripting.mod;

import com.lx862.mtrscripting.core.api.MTRScriptingAPI;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public class MTRScriptingMod {
    public static final Logger LOGGER = LogManager.getLogger("MTR Scripting via JCM");
    private static final String MOD_ID = "mtrscripting";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void init() {
        MTRScriptingAPI.registerAddonVersion(MOD_ID, resolveJcmVersion());
        invokeMtrContentScriptingRegister();
    }

    private static String resolveJcmVersion() {
        try {
            Class<?> jcmClass = Class.forName("com.lx862.jcm.mod.JCM");
            Field buildMetadataField = jcmClass.getField("buildMetadata");
            Object buildMetadata = buildMetadataField.get(null);
            Field versionField = buildMetadata.getClass().getField("version");
            Object version = versionField.get(buildMetadata);
            return version instanceof String str ? str : "unknown";
        } catch (ReflectiveOperationException ignored) {
            return "unknown";
        }
    }

    private static void invokeMtrContentScriptingRegister() {
        try {
            Class<?> scriptingClass = Class.forName("com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting");
            Method registerMethod = scriptingClass.getMethod("register");
            registerMethod.invoke(null);
        } catch (ReflectiveOperationException ignored) {
            // The focused main source-set compile may exclude the full scripting runtime.
        }
    }
}
