package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.config.JCMClientConfig;
import com.lx862.jcm.mod.config.JCMClientConfig.TrackedValue;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class ClientConfigScreen extends Screen {
    private final Screen parent;
    private final Map<TrackedValue<Boolean>, Boolean> changes = new HashMap<>();
    private boolean failed;

    public ClientConfigScreen(Screen parent) {
        super(Component.translatable("gui.jsblock.brand"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        var config = JCMClientConfig.INSTANCE;
        int y = height / 2 - 94;
        toggle(y, "disable_rendering", config.disableRendering);
        toggle(y + 22, "hide_riding_vehicle", config.mtrPatch.hideRidingVehicle);
        toggle(y + 44, "disable_scripting", config.scripting.skipScriptParsing);
        toggle(y + 66, "script_debug_mode", config.scripting.scriptDebugMode);
        toggle(y + 88, "script_show_log_source", config.scripting.showLogSource);
        toggle(y + 110, "debug_mode", config.debugMode);
        toggle(y + 132, "disable_rail_rendering", config.mtrPatch.disableRailRendering);
        toggle(y + 154, "dashboard_tooltips", config.mtrPatch.showDashboardTooltip);
        addRenderableWidget(Button.builder(Component.translatable("gui.jsblock.config.save"), button -> {
            try {
                config.saveChanges(changes);
                onClose();
            } catch (IOException exception) {
                failed = true;
                org.slf4j.LoggerFactory.getLogger(ClientConfigScreen.class).error("Cannot save JCM settings", exception);
            }
        }).bounds(width / 2 - 145, y + 180, 142, 20).build());
        addRenderableWidget(Button.builder(Component.translatable("gui.jsblock.config.discard"), button -> onClose())
                .bounds(width / 2 + 3, y + 180, 142, 20).build());
    }

    private void toggle(int y, String key, TrackedValue<Boolean> setting) {
        Component label = Component.translatable("gui.jsblock.config.listview.title." + key);
        addRenderableWidget(Button.builder(CommonComponents.optionStatus(label, changes.getOrDefault(setting, setting.value())), button -> {
            boolean next = !changes.getOrDefault(setting, setting.value());
            if (next == setting.value()) changes.remove(setting);
            else changes.put(setting, next);
            button.setMessage(CommonComponents.optionStatus(label, next));
        }).bounds(width / 2 - 145, y, 290, 20).build());
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        graphics.drawCenteredString(font, failed ? Component.translatable("gui.jsblock.config.fail") : title,
                width / 2, height / 2 - 111, failed ? 0xFF7777 : 0xFFFFFF);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }
}
