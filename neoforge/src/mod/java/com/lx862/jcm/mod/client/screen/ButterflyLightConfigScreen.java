package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.ButterflyLightSavePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;

public final class ButterflyLightConfigScreen extends Screen {
    private final BlockPos blockPos;
    private final int initialSecondsToBlink;
    private EditBox secondsBox;
    private Button saveButton;

    public ButterflyLightConfigScreen(BlockPos blockPos, int secondsToBlink) {
        super(Component.translatable("block.jsblock.butterfly_light"));
        this.blockPos = blockPos;
        this.initialSecondsToBlink = secondsToBlink;
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int top = height / 2 - 26;

        secondsBox = new EditBox(font, centerX - 100, top, 200, 20, Component.translatable("gui.jsblock.butterfly_light.countdown"));
        secondsBox.setValue(String.valueOf(initialSecondsToBlink));
        secondsBox.setResponder(value -> updateSaveButtonState());
        addRenderableWidget(secondsBox);

        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .pos(centerX - 100, top + 34)
                .size(96, 20)
                .build());

        saveButton = addRenderableWidget(Button.builder(Component.translatable("gui.jsblock.block_config.save"), button -> save())
                .pos(centerX + 4, top + 34)
                .size(96, 20)
                .build());

        setInitialFocus(secondsBox);
        updateSaveButtonState();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = width / 2;
        int top = height / 2 - 26;
        guiGraphics.drawCenteredString(font, title, centerX, top - 20, 0xFFFFFF);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.butterfly_light.countdown"), centerX - 100, top - 12, 0xA0A0A0, false);
    }

    private void save() {
        Integer secondsToBlink = parseNonNegativeInt(secondsBox.getValue());
        if (secondsToBlink == null) {
            return;
        }

        NeoForgeNetworking.sendToServer(new ButterflyLightSavePayload(blockPos, secondsToBlink));
        onClose();
    }

    private void updateSaveButtonState() {
        saveButton.active = parseNonNegativeInt(secondsBox.getValue()) != null;
    }

    private static Integer parseNonNegativeInt(String value) {
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed < 0 ? null : parsed;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
