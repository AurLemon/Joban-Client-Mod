package com.lx862.jcm.mod.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

abstract class BlockConfigListScreen extends BlockConfigScreen {
    protected final JcmListView listView = new JcmListView();

    protected BlockConfigListScreen(Component title, BlockPos blockPos) {
        super(title, blockPos);
    }

    @Override
    protected void init() {
        int contentWidth = getContentWidth();
        int startX = (width - contentWidth) / 2;
        int startY = TEXT_PADDING * 5;
        int maxListHeight = Math.max(80, height - startY - BOTTOM_ROW_MARGIN * 2 - 20);
        int listViewHeight = Math.min(maxListHeight, Math.max(160, (int) ((height - 60) * 0.75)));

        listView.clear();
        listView.setBounds(startX, startY, contentWidth, listViewHeight);
        addConfigEntries();
        listView.positionWidgets();

        int bottomY = startY + listViewHeight + BOTTOM_ROW_MARGIN;
        addBottomButtons(startX, bottomY, contentWidth);
        updateSaveButtonState();
    }

    protected abstract void addConfigEntries();

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        listView.renderBackgroundAndLabels(guiGraphics, font, mouseX, mouseY);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (listView.mouseScrolled(mouseX, mouseY, scrollY)) {
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (listView.mouseClicked(mouseX, mouseY, button)) {
            return true;
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (listView.mouseReleased(button)) {
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }

    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double dragX, double dragY) {
        if (listView.mouseDragged(button, dragY)) {
            return true;
        }
        return super.mouseDragged(mouseX, mouseY, button, dragX, dragY);
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (getFocused() == null && listView.keyPressed(keyCode)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }
}
