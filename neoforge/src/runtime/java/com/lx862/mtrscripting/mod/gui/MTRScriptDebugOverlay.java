package com.lx862.mtrscripting.mod.gui;

import com.lx862.jcm.mod.client.JCMClientReloadHooks;
import com.lx862.jcm.mod.client.screen.PidsPresetCatalog;
import com.lx862.jcm.mod.config.JCMClientConfig;
import com.lx862.jcm.mod.scripting.pids.PIDSScripts;
import com.lx862.mtrscripting.core.primitive.ScriptInstance;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import org.lwjgl.glfw.GLFW;

public final class MTRScriptDebugOverlay {
    private static final KeyMapping PREV = key("source_previous", GLFW.GLFW_KEY_LEFT_BRACKET);
    private static final KeyMapping NEXT = key("source_next", GLFW.GLFW_KEY_RIGHT_BRACKET);
    private static final KeyMapping RELOAD = key("reload", GLFW.GLFW_KEY_R);
    private static boolean pids;

    private MTRScriptDebugOverlay() {}

    private static KeyMapping key(String id, int defaultKey) {
        return new KeyMapping("gui.jsblock.keybinds.script_debug_" + id, defaultKey, "category.jsblock.keybinding");
    }

    public static void registerKeys(RegisterKeyMappingsEvent event) {
        event.register(PREV);
        event.register(NEXT);
        event.register(RELOAD);
    }

    public static void tick() {
        var client = Minecraft.getInstance();
        boolean enabled = JCMClientConfig.INSTANCE.scripting.scriptDebugMode.value() && client.screen == null;
        while (PREV.consumeClick()) if (enabled) pids = !pids;
        while (NEXT.consumeClick()) if (enabled) pids = !pids;
        while (RELOAD.consumeClick()) {
            if (!enabled) continue;
            if (client.options.keyShift.isDown()) PidsPresetCatalog.invalidate();
            else if (client.options.keySprint.isDown()) JCMClientReloadHooks.reloadMtrScripts();
        }
    }

    public static void render(RenderGuiEvent.Post event) {
        if (!JCMClientConfig.INSTANCE.scripting.scriptDebugMode.value()) return;
        var client = Minecraft.getInstance();
        if (client.screen != null || client.level == null || client.options.hideGui || !MTRContentScripting.isReady()) return;
        var graphics = event.getGuiGraphics();
        Map<String, ScriptInstance<?>> instances = new LinkedHashMap<>();
        if (pids) PIDSScripts.collectDebugInstances(instances);
        else MTRContentScripting.getScriptManager().getInstanceManager().getInstances()
                .forEach((key, instance) -> instances.put(key.toString(), instance));
        int y = 8;
        graphics.drawString(client.font, (pids ? "[PIDS]  MTR" : "PIDS  [MTR]") + "  " + instances.size(), 8, y, 0xFFFF88);
        if (!pids) {
            graphics.drawString(client.font, "Stops " + VehicleDataCache.stopsDataByteCounter
                    + " B / MTR " + VehicleDataCache.mtrDataByteCounter + " B", 8, y += 11, 0xCCCCFF);
        }
        for (var entry : instances.entrySet()) {
            if (y + 22 > graphics.guiHeight()) break;
            var instance = entry.getValue();
            var script = instance.getScript();
            boolean failed = script.duringFailCooldown();
            String label = entry.getKey() + "  " + (failed ? String.valueOf(script.getCapturedScriptException())
                    : String.format(Locale.ROOT, "%.2f ms", instance.getLastExecutionDurationMs()));
            graphics.drawString(client.font, client.font.plainSubstrByWidth(label, graphics.guiWidth() - 16),
                    8, y += 11, failed ? 0xFF8888 : 0xFFFFFF);
            for (var info : instance.getContextObject().getDebugInfo()) {
                if (y + 22 > graphics.guiHeight()) break;
                graphics.drawString(client.font, client.font.plainSubstrByWidth(info.toString(), graphics.guiWidth() - 26),
                        18, y += 11, 0xCCCCFF);
            }
        }
    }
}
