package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.FareSaverSavePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class FareSaverConfigScreen extends Screen {
    private final BlockPos blockPos;
    private final String initialPrefix;
    private final int initialDiscount;
    private EditBox prefixBox;
    private EditBox discountBox;
    private Button saveButton;

    public FareSaverConfigScreen(BlockPos blockPos, String prefix, int discount) {
        super(Component.translatable("block.jsblock.fare_saver"));
        this.blockPos = blockPos;
        this.initialPrefix = prefix;
        this.initialDiscount = discount;
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int top = height / 2 - 40;

        prefixBox = new EditBox(font, centerX - 100, top, 200, 20, Component.translatable("gui.jsblock.faresaver.prefix"));
        prefixBox.setValue(initialPrefix);
        prefixBox.setMaxLength(4);
        prefixBox.setResponder(ignored -> updateSaveButtonState());
        addRenderableWidget(prefixBox);

        discountBox = new EditBox(font, centerX - 100, top + 34, 200, 20, Component.translatable("gui.jsblock.faresaver.discount"));
        discountBox.setValue(String.valueOf(initialDiscount));
        discountBox.setResponder(ignored -> updateSaveButtonState());
        addRenderableWidget(discountBox);

        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .pos(centerX - 100, top + 78)
                .size(96, 20)
                .build());

        saveButton = addRenderableWidget(Button.builder(Component.translatable("gui.jsblock.block_config.save"), button -> save())
                .pos(centerX + 4, top + 78)
                .size(96, 20)
                .build());

        setInitialFocus(prefixBox);
        updateSaveButtonState();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = width / 2;
        int top = height / 2 - 40;
        guiGraphics.drawCenteredString(font, title, centerX, top - 20, 0xFFFFFF);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.faresaver.prefix"), centerX - 100, top - 12, 0xA0A0A0, false);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.faresaver.discount"), centerX - 100, top + 22, 0xA0A0A0, false);
    }

    private void save() {
        Integer discount = parseNonNegativeInt(discountBox.getValue());
        if (discount == null) {
            return;
        }

        String prefix = prefixBox.getValue().trim();
        NeoForgeNetworking.sendToServer(new FareSaverSavePayload(blockPos, prefix.isEmpty() ? "$" : prefix, discount));
        onClose();
    }

    private void updateSaveButtonState() {
        if (saveButton != null) {
            saveButton.active = parseNonNegativeInt(discountBox.getValue()) != null;
        }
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
