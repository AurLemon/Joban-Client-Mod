package com.lx862.jcm.mod.client.screen;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class PidsPresetSelectScreen extends Screen {
    private static final int PREVIEW_WIDTH = 96;
    private static final int PREVIEW_HEIGHT = 36;
    private static final int ROW_HEIGHT = 44;
    private static final int LIST_HEIGHT = 176;

    private final BlockPos blockPos;
    private final Screen returnScreen;
    private final String selectedPresetId;
    private final String pidsType;
    private final List<PidsPresetCatalog.PresetDefinition> presets = new ArrayList<>();
    private final List<Button> presetButtons = new ArrayList<>();
    private double scrollOffset;

    public PidsPresetSelectScreen(BlockPos blockPos, String pidsType, String selectedPresetId, Screen returnScreen) {
        super(Component.literal("Select Preset"));
        this.blockPos = blockPos;
        this.pidsType = pidsType;
        this.selectedPresetId = selectedPresetId;
        this.returnScreen = returnScreen;
        this.presets.addAll(PidsPresetCatalog.getAllowedPresets(pidsType));
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int top = getListTop();
        presetButtons.clear();

        for (int i = 0; i < presets.size(); i++) {
            PidsPresetCatalog.PresetDefinition preset = presets.get(i);
            boolean isSelected = preset.id().equals(selectedPresetId);
            Button button = addRenderableWidget(Button.builder(
                            Component.literal((isSelected ? "[Selected] " : "") + preset.displayName()),
                            pressedButton -> choose(preset.id()))
                    .pos(centerX - 32, top + 18 + i * ROW_HEIGHT)
                    .size(162, 20)
                    .build());
            button.active = !isSelected && preset.isSupportedInMvp();
            presetButtons.add(button);
        }

        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> closeToReturnScreen())
                .pos(centerX - 130, top + LIST_HEIGHT + 18)
                .size(260, 20)
                .build());

        updateButtonPositions();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = width / 2;
        int top = getListTop();
        guiGraphics.drawCenteredString(font, title, centerX, top - 18, 0xFFFFFF);
        guiGraphics.drawString(font, Component.literal("Filtered for type: " + pidsType), centerX - 130, top - 2, 0xA0A0A0, false);
        guiGraphics.drawString(font, Component.literal("Unsupported presets are listed but disabled"), centerX - 130, top + 8, 0xD8B050, false);
        guiGraphics.fill(centerX - 132, top + 12, centerX + 132, top + 12 + LIST_HEIGHT, 0x55101010);

        for (int i = 0; i < presets.size(); i++) {
            PidsPresetCatalog.PresetDefinition preset = presets.get(i);
            int cardTop = top + 14 + i * ROW_HEIGHT - (int) scrollOffset;
            if (cardTop + PREVIEW_HEIGHT < top + 12 || cardTop > top + 12 + LIST_HEIGHT) {
                continue;
            }
            int previewLeft = centerX - 130;
            int previewTop = cardTop;
            guiGraphics.fill(previewLeft - 1, previewTop - 1, previewLeft + PREVIEW_WIDTH + 1, previewTop + PREVIEW_HEIGHT + 1, 0xFF404040);
            drawPresetTexture(guiGraphics, preset, previewLeft, previewTop, PREVIEW_WIDTH, PREVIEW_HEIGHT);
            guiGraphics.drawString(font, Component.literal(preset.id()), centerX - 32, cardTop + 24, 0x909090, false);
            if (preset.scripted()) {
                int color = preset.usesNativeMvpRenderer() ? 0x70B070 : 0xE07070;
                guiGraphics.drawString(font, Component.literal(preset.supportStatusText()), centerX - 32, cardTop + 34, color, false);
            }
        }
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        double previousOffset = scrollOffset;
        scrollOffset = Math.max(0.0D, Math.min(getMaxScroll(), scrollOffset - scrollY * 18.0D));
        if (previousOffset != scrollOffset) {
            updateButtonPositions();
            return true;
        }
        return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
    }

    @Override
    public void onClose() {
        closeToReturnScreen();
    }

    private void choose(String presetId) {
        Minecraft.getInstance().setScreen(PidsConfigScreen.createRestored(
                blockPos,
                PidsConfigScreen.captureState(returnScreen),
                null,
                presetId));
    }

    private void closeToReturnScreen() {
        Minecraft.getInstance().setScreen(PidsConfigScreen.createRestored(
                blockPos,
                PidsConfigScreen.captureState(returnScreen),
                null,
                null));
    }

    private void drawPresetTexture(GuiGraphics guiGraphics, PidsPresetCatalog.PresetDefinition preset, int x, int y, int width, int height) {
        if (preset.thumbnail() == null) {
            guiGraphics.fill(x, y, x + width, y + height, 0xFF202020);
            return;
        }
        guiGraphics.blit(preset.thumbnail(), x, y, 0, 0.0F, 0.0F, width, height, width, height);
    }

    private int getListTop() {
        return Math.max(20, height / 2 - 110);
    }

    private double getMaxScroll() {
        return Math.max(0, presets.size() * ROW_HEIGHT - LIST_HEIGHT + 8);
    }

    private void updateButtonPositions() {
        int centerX = width / 2;
        int top = getListTop();
        int clipTop = top + 12;
        int clipBottom = clipTop + LIST_HEIGHT;
        for (int i = 0; i < presetButtons.size(); i++) {
            Button button = presetButtons.get(i);
            int y = top + 18 + i * ROW_HEIGHT - (int) scrollOffset;
            button.setPosition(centerX - 32, y);
            boolean visible = y + button.getHeight() > clipTop && y < clipBottom;
            button.visible = visible;
            if (!visible) {
                button.setPosition(-1000, -1000);
            }
        }
    }
}
