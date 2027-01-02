package com.lx862.jcm.mod.client.screen;

import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

abstract class BlockConfigScreen extends JcmTitledScreen {
    protected final BlockPos blockPos;
    protected Button saveButton;
    protected Button discardButton;
    private boolean discardConfig;

    protected BlockConfigScreen(Component title, BlockPos blockPos) {
        super(title);
        this.blockPos = blockPos;
    }

    protected void addBottomButtons(int x, int y, int totalWidth) {
        int gap = 20;
        int buttonWidth = Math.max(60, (totalWidth - gap) / 2);
        saveButton = addRenderableWidget(Button.builder(
                        Component.translatable("gui.jsblock.block_config.save"),
                        button -> {
                            if (canSave()) {
                                discardConfig = false;
                                onClose();
                            }
                        })
                .pos(x, y)
                .size(buttonWidth, 20)
                .build());

        discardButton = addRenderableWidget(Button.builder(
                        Component.translatable("gui.jsblock.block_config.discard"),
                        button -> {
                            discardConfig = true;
                            onClose();
                        })
                .pos(x + totalWidth - buttonWidth, y)
                .size(buttonWidth, 20)
                .build());
    }

    @Override
    protected Component getScreenSubtitle() {
        return buildBlockSubtitle(blockPos);
    }

    protected boolean canSave() {
        return true;
    }

    protected void updateSaveButtonState() {
        if (saveButton != null) {
            saveButton.active = canSave();
        }
    }

    @Override
    public void onClose() {
        if (!discardConfig && canSave()) {
            onSave();
        }
        super.onClose();
    }

    protected abstract void onSave();
}
