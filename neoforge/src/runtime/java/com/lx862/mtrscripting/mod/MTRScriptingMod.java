package com.lx862.mtrscripting.mod;

import com.google.gson.JsonParser;
import com.lx862.mtrscripting.core.api.MTRScriptingAPI;
import net.minecraft.resources.ResourceLocation;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

import java.io.IOException;
import java.io.InputStreamReader;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;

public class MTRScriptingMod {
    public static final Logger LOGGER = LogManager.getLogger("MTR Scripting via JCM");
    private static final String MOD_ID = "mtrscripting";

    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }

    public static void init() {
        String version = resolveJcmVersion();
        MTRScriptingAPI.registerAddonVersion(MOD_ID, version);
        MTRScriptingAPI.registerAddonVersion("jcm", version);
        invokeMtrContentScriptingRegister();
    }

    private static String resolveJcmVersion() {
        // Scripts expect the base mod version, without the Minecraft suffix.
        try (var stream = MTRScriptingMod.class.getResourceAsStream("/build_metadata.json")) {
            if (stream == null) return "unknown";
            var metadata = JsonParser.parseReader(new InputStreamReader(stream, StandardCharsets.UTF_8)).getAsJsonObject();
            return metadata.has("version") ? metadata.get("version").getAsString() : "unknown";
        } catch (IOException | RuntimeException error) {
            LOGGER.warn("Cannot read JCM build metadata", error);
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
