package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.SubsidyMachineSavePayload;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.core.BlockPos;

public final class SubsidyMachineConfigScreen extends Screen {
    private final BlockPos blockPos;
    private final int initialSubsidyAmount;
    private final int initialCooldown;
    private EditBox subsidyAmountBox;
    private EditBox cooldownBox;

    public SubsidyMachineConfigScreen(BlockPos blockPos, int subsidyAmount, int cooldown) {
        super(Component.translatable("block.jsblock.subsidy_machine"));
        this.blockPos = blockPos;
        this.initialSubsidyAmount = subsidyAmount;
        this.initialCooldown = cooldown;
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int top = height / 2 - 40;

        subsidyAmountBox = new EditBox(font, centerX - 100, top, 200, 20, Component.translatable("gui.jsblock.subsidy_machine.price"));
        subsidyAmountBox.setValue(String.valueOf(initialSubsidyAmount));
        subsidyAmountBox.setResponder(value -> updateSaveButtonState());
        addRenderableWidget(subsidyAmountBox);

        cooldownBox = new EditBox(font, centerX - 100, top + 34, 200, 20, Component.translatable("gui.jsblock.subsidy_machine.cooldown"));
        cooldownBox.setValue(String.valueOf(initialCooldown));
        cooldownBox.setResponder(value -> updateSaveButtonState());
        addRenderableWidget(cooldownBox);

        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .pos(centerX - 100, top + 78)
                .size(96, 20)
                .build());

        addRenderableWidget(Button.builder(Component.translatable("gui.jsblock.block_config.save"), button -> save())
                .pos(centerX + 4, top + 78)
                .size(96, 20)
                .build());

        setInitialFocus(subsidyAmountBox);
        updateSaveButtonState();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = width / 2;
        int top = height / 2 - 40;
        guiGraphics.drawCenteredString(font, title, centerX, top - 20, 0xFFFFFF);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.subsidy_machine.price"), centerX - 100, top - 12, 0xA0A0A0, false);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.subsidy_machine.cooldown"), centerX - 100, top + 22, 0xA0A0A0, false);
    }

    private void save() {
        Integer subsidyAmount = parseNonNegativeInt(subsidyAmountBox.getValue());
        Integer cooldown = parseNonNegativeInt(cooldownBox.getValue());
        if (subsidyAmount == null || cooldown == null) {
            return;
        }

        NeoForgeNetworking.sendToServer(new SubsidyMachineSavePayload(blockPos, subsidyAmount, cooldown));
        onClose();
    }

    private void updateSaveButtonState() {
        for (var child : children()) {
            if (child instanceof Button button && Component.translatable("gui.jsblock.block_config.save").getString().equals(button.getMessage().getString())) {
                button.active = parseNonNegativeInt(subsidyAmountBox.getValue()) != null && parseNonNegativeInt(cooldownBox.getValue()) != null;
            }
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
