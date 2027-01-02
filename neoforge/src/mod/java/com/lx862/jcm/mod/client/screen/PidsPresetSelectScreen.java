package com.lx862.jcm.mod.client.screen;

import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class PidsPresetSelectScreen extends JcmTitledScreen {
    private static final ResourceLocation PIDS_PREVIEW_BASE =
            ResourceLocation.fromNamespaceAndPath("jsblock", "textures/gui/pids_preview.png");

    private final PidsConfigScreen returnScreen;
    private final String pidsType;
    private final String selectedPresetId;
    private final JcmListView listView = new JcmListView();
    private EditBox searchBox;
    private String searchQuery = "";

    public PidsPresetSelectScreen(String pidsType, String selectedPresetId, PidsConfigScreen returnScreen) {
        super(Component.translatable("gui.jsblock.pids_preset.title"));
        this.pidsType = pidsType;
        this.selectedPresetId = selectedPresetId == null ? "" : selectedPresetId;
        this.returnScreen = returnScreen;
    }

    @Override
    protected Component getScreenSubtitle() {
        return Component.translatable("gui.jsblock.pids_preset.subtitle", selectedPresetId);
    }

    @Override
    protected void init() {
        int contentWidth = getContentWidth();
        int startX = (width - contentWidth) / 2;
        int searchStartY = TEXT_PADDING * 5;
        int listStartY = searchStartY + TEXT_PADDING * 3;
        int maxListHeight = Math.max(80, height - listStartY - BOTTOM_ROW_MARGIN * 2);
        int listViewHeight = Math.min(maxListHeight, (int) ((height - 60) * 0.76));

        Component searchHint = Component.translatable("gui.jsblock.widget.search");
        searchBox = new EditBox(font, startX, searchStartY, contentWidth, 22, searchHint);
        searchBox.setMaxLength(60);
        searchBox.setHint(searchHint);
        searchBox.setValue(searchQuery);
        searchBox.setResponder(value -> {
            searchQuery = value;
            listView.setSearchTerm(value);
        });
        addRenderableWidget(searchBox);

        listView.clear();
        listView.setBounds(startX, listStartY, contentWidth, listViewHeight);
        addPresetEntries();
        listView.setSearchTerm(searchQuery);

        setInitialFocus(searchBox);
    }

    private void addPresetEntries() {
        List<PidsPresetCatalog.PresetDefinition> builtInPresets = PidsPresetCatalog.getBuiltInPresets(pidsType);
        listView.addCategory(Component.translatable("gui.jsblock.pids_preset.listview.category.builtin"));
        for (PidsPresetCatalog.PresetDefinition preset : builtInPresets) {
            addPreset(preset);
        }

        List<PidsPresetCatalog.PresetDefinition> customPresets = PidsPresetCatalog.getCustomPresets(pidsType);
        if (!customPresets.isEmpty()) {
            listView.addCategory(Component.translatable("gui.jsblock.pids_preset.listview.category.custom"));
            for (PidsPresetCatalog.PresetDefinition preset : customPresets) {
                addPreset(preset);
            }
        }
    }

    private void addPreset(PidsPresetCatalog.PresetDefinition preset) {
        boolean isSelected = preset.id().equals(selectedPresetId);
        Component buttonText = Component.translatable(
                isSelected ? "gui.jsblock.pids_preset.listview.widget.selected" : "gui.jsblock.pids_preset.listview.widget.choose");
        Button selectButton = addRenderableWidget(Button.builder(buttonText, button -> choose(preset.id()))
                .size(60, 20)
                .build());
        selectButton.active = !isSelected && preset.isSupportedInMvp();

        listView.addEntry(
                Component.literal(preset.name()),
                selectButton,
                26,
                (guiGraphics, x, y, width, height) -> drawPIDSPreview(preset, guiGraphics, x, y, width, height, false),
                preset.id());
    }

    public static void drawPIDSPreview(
            PidsPresetCatalog.PresetDefinition preset,
            GuiGraphics guiGraphics,
            int startX,
            int startY,
            int width,
            int height,
            boolean backgroundOnly) {
        int offset = Math.max(2, Math.round(height * 6.0F / 21.0F));

        guiGraphics.blit(PIDS_PREVIEW_BASE, startX, startY, 0, 0F, 0F, width, height, width, height);
        if (preset == null) {
            return;
        }

        if (preset.thumbnail() != null) {
            int thumbX = startX + 1;
            int thumbY = startY + offset;
            int thumbW = Math.max(1, width - 2);
            int thumbH = Math.max(1, height - offset - 3);
            PidsAnimation.preview(guiGraphics, preset.thumbnail(), thumbX, thumbY, thumbW, thumbH);
        }

        if (!backgroundOnly) {
            double perRow = height / 8.5;
            int rowHeight = Math.max(1, (int) Math.round(height / 24.0));
            int textColor = 0xFF000000 | (preset.textColor() & 0xFFFFFF);
            for (int i = 0; i < 4; i++) {
                if (preset.isRowHidden(i)) {
                    continue;
                }
                int curY = (int) Math.round(startY + offset + ((i + 1) * perRow));
                int leftW = Math.max(1, (int) Math.round(width * 0.55));
                int dotX = startX + (int) Math.round(width * 0.65);
                int etaX = startX + (int) Math.round(width * 0.75);
                int etaW = Math.max(1, (int) Math.round(width * 0.2));
                guiGraphics.fill(startX + 2, curY, startX + 2 + leftW, curY + rowHeight, textColor);
                guiGraphics.fill(dotX, curY, dotX + rowHeight, curY + rowHeight, textColor);
                guiGraphics.fill(etaX, curY, etaX + etaW, curY + rowHeight, textColor);
            }
        }
    }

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
        if (getFocused() != searchBox && listView.keyPressed(keyCode)) {
            return true;
        }
        return super.keyPressed(keyCode, scanCode, modifiers);
    }

    private void choose(String presetId) {
        returnScreen.setSelectedPreset(presetId);
        onClose();
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreen(returnScreen);
    }
}
