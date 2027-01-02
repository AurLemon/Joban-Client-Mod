package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.PidsSavePayload;
import com.lx862.jcm.mod.util.PidsPlatformResolver;
import com.lx862.jcm.mod.util.PidsPresetResolver;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.mtr.core.data.Platform;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongIterator;

public class PidsConfigScreen extends BlockConfigListScreen {
    private static final int MAX_MESSAGE_LENGTH = 100;

    protected final String pidsType;
    protected final String[] customMessages;
    protected final boolean[] rowHidden;
    protected boolean hidePlatformNumber;
    protected String presetId;
    protected LongAVLTreeSet filteredPlatforms;

    public PidsConfigScreen(
            Component title,
            BlockPos blockPos,
            String pidsType,
            String[] customMessages,
            boolean[] rowHidden,
            boolean hidePlatformNumber,
            String presetId,
            long[] platformIds) {
        super(title, blockPos);
        this.pidsType = pidsType;
        this.customMessages = customMessages.clone();
        this.rowHidden = new boolean[customMessages.length];
        for (int i = 0; i < this.rowHidden.length; i++) {
            this.rowHidden[i] = i < rowHidden.length && rowHidden[i];
        }
        this.hidePlatformNumber = hidePlatformNumber;
        this.presetId = presetId == null ? "" : presetId;
        this.filteredPlatforms = new LongAVLTreeSet(platformIds);
    }

    @Override
    protected void addConfigEntries() {
        // Preset row
        Button choosePresetButton = addRenderableWidget(Button.builder(
                        Component.translatable("gui.jsblock.pids.listview.widget.choose_preset"),
                        button -> openPresetSelector())
                .size(60, 20)
                .build());
        listView.addEntry(
                Component.translatable("gui.jsblock.pids.listview.title.pids_preset"),
                choosePresetButton,
                26,
                (guiGraphics, x, y, width, height) -> PidsPresetSelectScreen.drawPIDSPreview(
                        PidsPresetCatalog.getPreset(resolveCurrentPresetId()),
                        guiGraphics,
                        x,
                        y,
                        width,
                        height,
                        true));

        // Filtered platform row
        Button choosePlatformButton = addRenderableWidget(Button.builder(
                        Component.translatable("gui.jsblock.pids.listview.widget.change_platform"),
                        button -> openPlatformSelector())
                .size(60, 20)
                .build());
        listView.addEntry(buildPlatformSummaryComponent(), choosePlatformButton);

        // Custom message + row hidden rows
        int innerWidth = Math.max(120, listView.getInnerWidth());
        Component messageHint = Component.translatable("gui.jsblock.pids.listview.widget.custom_message");
        Component hideRowLabel = Component.translatable("gui.jsblock.pids.listview.widget.row_hidden");

        for (int i = 0; i < customMessages.length; i++) {
            final int index = i;
            Checkbox rowHiddenCheckbox = addRenderableWidget(Checkbox.builder(hideRowLabel, font)
                    .selected(rowHidden[index])
                    .onValueChange((checkbox, selected) -> rowHidden[index] = selected)
                    .build());

            int messageWidth = Math.max(60, innerWidth - rowHiddenCheckbox.getWidth() - 8);
            EditBox messageBox = new EditBox(font, 0, 0, messageWidth, 20, messageHint);
            messageBox.setMaxLength(MAX_MESSAGE_LENGTH);
            messageBox.setHint(messageHint);
            messageBox.setValue(customMessages[index] == null ? "" : customMessages[index]);
            messageBox.setResponder(value -> customMessages[index] = value);
            addRenderableWidget(messageBox);

            listView.addFullWidthRow(List.of(messageBox, rowHiddenCheckbox), 8);
        }

        // Hide platform number row
        Checkbox hidePlatformCheckbox = addRenderableWidget(Checkbox.builder(Component.empty(), font)
                .selected(hidePlatformNumber)
                .onValueChange((checkbox, selected) -> hidePlatformNumber = selected)
                .build());
        listView.addEntry(
                Component.translatable("gui.jsblock.pids.listview.title.hide_platform_number"),
                hidePlatformCheckbox);
    }

    @Override
    protected void onSave() {
        NeoForgeNetworking.sendToServer(new PidsSavePayload(
                blockPos,
                customMessages,
                rowHidden,
                hidePlatformNumber,
                resolveCurrentPresetId(),
                filteredPlatforms.toLongArray()));
    }

    protected String resolveCurrentPresetId() {
        String trimmed = presetId == null ? "" : presetId.trim();
        return trimmed.isEmpty() ? PidsPresetResolver.getDefaultPresetIdForType(pidsType) : trimmed;
    }

    private Component buildPlatformSummaryComponent() {
        if (filteredPlatforms.isEmpty()) {
            return Component.translatable("gui.jsblock.pids.listview.title.filtered_platform.nearby");
        }
        List<String> platformNames = new ArrayList<>();
        LongIterator iterator = filteredPlatforms.iterator();
        while (iterator.hasNext()) {
            Platform platform = PidsPlatformResolver.resolvePlatform(iterator.nextLong());
            if (platform == null || platform.getName() == null || platform.getName().isEmpty()) {
                platformNames.add("?");
            } else {
                platformNames.add(platform.getName());
            }
        }
        return Component.translatable("gui.jsblock.pids.listview.title.filtered_platform", String.join(",", platformNames));
    }

    private void openPresetSelector() {
        if (minecraft != null) {
            minecraft.setScreen(new PidsPresetSelectScreen(pidsType, resolveCurrentPresetId(), this));
        }
    }

    private void openPlatformSelector() {
        if (minecraft != null) {
            minecraft.setScreen(new PidsPlatformSelectScreen(blockPos, filteredPlatforms, this));
        }
    }

    void setSelectedPreset(String presetId) {
        this.presetId = presetId == null ? "" : presetId;
    }

    void setSelectedPlatforms(LongAVLTreeSet selectedPlatforms) {
        this.filteredPlatforms = new LongAVLTreeSet(selectedPlatforms);
    }
}
