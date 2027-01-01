package com.lx862.jcm.mod.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class PidsPresetSelectScreen extends PidsScrollableScreen {
    private static final int PREVIEW_WIDTH = 96;
    private static final int PREVIEW_HEIGHT = 36;
    private static final int ROW_HEIGHT = 44;

    private final PidsConfigScreen returnScreen;
    private final String selectedPresetId;
    private final List<PidsPresetCatalog.PresetDefinition> allowed;
    private EditBox search;
    private final List<PidsPresetCatalog.PresetDefinition> presets = new ArrayList<>();

    public PidsPresetSelectScreen(String pidsType, String selectedPresetId, PidsConfigScreen returnScreen) {
        super(Component.translatable("gui.jsblock.pids_preset.title"));
        this.selectedPresetId = selectedPresetId;
        this.returnScreen = returnScreen;
        this.allowed = PidsPresetCatalog.getAllowedPresets(pidsType);
    }

    @Override
    protected void init() {
        Component hint = Component.translatable("gui.jsblock.widget.search");
        search = new EditBox(font, 0, 0, 260, 20, hint);
        search.setMaxLength(60);
        search.setHint(hint);
        search.setResponder(this::filter);
        filter("");
    }

    private void filter(String input) {
        String query = input.strip().toLowerCase(Locale.ROOT);
        presets.clear();
        for (var preset : allowed) {
            if (preset.id().toLowerCase(Locale.ROOT).contains(query)
                    || preset.displayName().toLowerCase(Locale.ROOT).contains(query)) presets.add(preset);
        }
        clearWidgets();
        int centerX = width / 2;
        int top = startLayout(54 + presets.size() * ROW_HEIGHT);
        search.setPosition(centerX - 130, top);
        addRenderableWidget(search);
        setInitialFocus(search);

        for (int i = 0; i < presets.size(); i++) {
            PidsPresetCatalog.PresetDefinition preset = presets.get(i);
            boolean isSelected = preset.id().equals(selectedPresetId);
            Button button = addRenderableWidget(Button.builder(
                            isSelected ? Component.translatable("gui.jsblock.pids_preset.listview.widget.selected").append(" ").append(preset.displayName()) : Component.literal(preset.displayName()),
                            pressedButton -> choose(preset.id()))
                    .pos(centerX - 32, top + 30 + i * ROW_HEIGHT)
                    .size(162, 20)
                    .build());
            button.active = !isSelected && preset.isSupportedInMvp();
        }

        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> closeToReturnScreen())
                .pos(centerX - 130, top + presets.size() * ROW_HEIGHT + 34)
                .size(260, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = width / 2;
        int top = contentTop();
        guiGraphics.drawCenteredString(font, title, centerX, top - 18, 0xFFFFFF);

        for (int i = 0; i < presets.size(); i++) {
            PidsPresetCatalog.PresetDefinition preset = presets.get(i);
            int cardTop = top + 28 + i * ROW_HEIGHT;
            if (cardTop + ROW_HEIGHT < 0 || cardTop >= height) {
                continue;
            }
            int previewLeft = centerX - 130;
            int previewTop = cardTop;
            guiGraphics.fill(previewLeft - 1, previewTop - 1, previewLeft + PREVIEW_WIDTH + 1, previewTop + PREVIEW_HEIGHT + 1, 0xFF404040);
            drawPresetTexture(guiGraphics, preset, previewLeft, previewTop, PREVIEW_WIDTH, PREVIEW_HEIGHT);
            guiGraphics.drawString(font, font.plainSubstrByWidth(preset.id(), 162), centerX - 32, cardTop + 24, 0x909090, false);
            if (preset.scripted()) {
                int color = preset.isSupportedInMvp() ? 0x70B070 : 0xE07070;
                guiGraphics.drawString(font, font.plainSubstrByWidth(preset.supportStatusText(), 162), centerX - 32, cardTop + 34, color, false);
            }
        }
    }

    @Override
    public void onClose() {
        closeToReturnScreen();
    }

    private void choose(String presetId) {
        returnScreen.setSelectedPreset(presetId);
        closeToReturnScreen();
    }

    private void closeToReturnScreen() {
        Minecraft.getInstance().setScreen(returnScreen);
    }

    private void drawPresetTexture(GuiGraphics guiGraphics, PidsPresetCatalog.PresetDefinition preset, int x, int y, int width, int height) {
        if (preset.thumbnail() == null) {
            guiGraphics.fill(x, y, x + width, y + height, 0xFF202020);
            return;
        }
        PidsAnimation.preview(guiGraphics, preset.thumbnail(), x, y, width, height);
    }
}
