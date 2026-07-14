package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.client.render.PidsRenderCalibrationFeature;
import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.PidsSavePayload;
import com.lx862.jcm.mod.util.PidsPresetResolver;
import com.lx862.jcm.mod.util.PidsPlatformResolver;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongIterator;

public class PidsConfigScreen extends Screen {
    private static final int PREVIEW_WIDTH = 96;
    private static final int PREVIEW_HEIGHT = 36;
    private static final int LABEL_COLOR = 0xA0A0A0;

    private final BlockPos blockPos;
    private final String pidsType;
    private final String[] customMessages;
    private final boolean[] rowHidden;
    private final boolean initialHidePlatformNumber;
    private final String initialPresetId;
    private final long[] initialPlatformIds;

    private EditBox presetIdBox;
    private EditBox platformIdsBox;
    private final List<EditBox> messageBoxes = new ArrayList<>();
    private final List<Checkbox> rowHiddenBoxes = new ArrayList<>();
    private Checkbox hidePlatformNumberCheckbox;
    private Button selectPresetButton;
    private Button nearbyButton;
    private Button selectPlatformsButton;
    private Button saveButton;
    private EditBox offsetXBox;
    private EditBox offsetYBox;
    private EditBox offsetZBox;
    private EditBox rotateXBox;
    private EditBox rotateYBox;
    private EditBox rotateZBox;
    private EditBox scaleBox;

    public PidsConfigScreen(
            Component title,
            BlockPos blockPos,
            String pidsType,
            String[] customMessages,
            boolean[] rowHidden,
            boolean hidePlatformNumber,
            String presetId,
            long[] platformIds) {
        super(title);
        this.blockPos = blockPos;
        this.pidsType = pidsType;
        this.customMessages = customMessages.clone();
        this.rowHidden = rowHidden.clone();
        this.initialHidePlatformNumber = hidePlatformNumber;
        this.initialPresetId = presetId;
        this.initialPlatformIds = platformIds.clone();
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int top = getTop();
        int left = centerX - 100;

        messageBoxes.clear();
        rowHiddenBoxes.clear();

        presetIdBox = new EditBox(font, left, top, 96, 20, Component.literal("Preset ID"));
        presetIdBox.setMaxLength(128);
        presetIdBox.setValue(initialPresetId);
        presetIdBox.setResponder(ignored -> updateSaveButtonState());
        addRenderableWidget(presetIdBox);

        selectPresetButton = addRenderableWidget(Button.builder(Component.literal("Choose Preset"), button -> openPresetSelector())
                .pos(left + 104, top)
                .size(96, 20)
                .build());

        platformIdsBox = new EditBox(font, left, top + 56, 200, 20, Component.literal("Platform IDs"));
        platformIdsBox.setMaxLength(256);
        platformIdsBox.setValue(joinPlatformIds(initialPlatformIds));
        platformIdsBox.setResponder(ignored -> updateSaveButtonState());
        addRenderableWidget(platformIdsBox);

        nearbyButton = addRenderableWidget(Button.builder(Component.literal("Use Nearby"), button -> fillNearbyPlatforms())
                .pos(centerX - 100, top + 80)
                .size(96, 20)
                .build());

        selectPlatformsButton = addRenderableWidget(Button.builder(Component.literal("Select"), button -> openPlatformSelector())
                .pos(centerX + 4, top + 80)
                .size(96, 20)
                .build());

        initProjectorControls(left, top + 108);

        int rowsTop = getRowsTop(top);
        for (int i = 0; i < customMessages.length; i++) {
            EditBox messageBox = new EditBox(font, centerX - 100, rowsTop + i * 24, 134, 20, Component.literal("Message " + (i + 1)));
            messageBox.setMaxLength(100);
            messageBox.setValue(customMessages[i] == null ? "" : customMessages[i]);
            messageBoxes.add(addRenderableWidget(messageBox));

            Checkbox checkbox = Checkbox.builder(Component.translatable("gui.jsblock.pids.listview.widget.row_hidden"), font)
                    .pos(centerX + 42, rowsTop + i * 24 + 1)
                    .selected(i < rowHidden.length && rowHidden[i])
                    .build();
            rowHiddenBoxes.add(addRenderableWidget(checkbox));
        }

        hidePlatformNumberCheckbox = addRenderableWidget(Checkbox.builder(
                        Component.translatable("gui.jsblock.pids.listview.title.hide_platform_number"),
                        font)
                .pos(centerX - 100, rowsTop + customMessages.length * 24 + 12)
                .selected(initialHidePlatformNumber)
                .build());

        int buttonsTop = rowsTop + customMessages.length * 24 + (PidsRenderCalibrationFeature.isEnabled() ? 64 : 38);
        if (PidsRenderCalibrationFeature.isEnabled()) {
            addRenderableWidget(Button.builder(Component.literal("Render Calibration"), button -> openRenderCalibration())
                    .pos(centerX - 100, rowsTop + customMessages.length * 24 + 36)
                    .size(200, 20)
                    .build());
        }
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .pos(centerX - 100, buttonsTop)
                .size(96, 20)
                .build());

        saveButton = addRenderableWidget(Button.builder(Component.translatable("gui.jsblock.block_config.save"), button -> save())
                .pos(centerX + 4, buttonsTop)
                .size(96, 20)
                .build());

        setInitialFocus(presetIdBox);
        updateSaveButtonState();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = width / 2;
        int top = getTop();
        int left = centerX - 100;
        guiGraphics.drawCenteredString(font, title, centerX, top - 18, 0xFFFFFF);
        guiGraphics.drawString(font, Component.literal("Preset ID"), left, top - 10, LABEL_COLOR, false);
        guiGraphics.drawString(font, Component.literal("Preset: " + PidsPresetCatalog.describePreset(presetIdBox.getValue().trim())), left, top + 24, 0x7FBF7F, false);
        renderPresetStatus(guiGraphics, left, top + 36);
        drawPresetPreview(guiGraphics, left + 104, top + 24, PREVIEW_WIDTH, PREVIEW_HEIGHT);
        guiGraphics.drawString(font, Component.literal("Platform IDs (comma separated)"), left, top + 44, LABEL_COLOR, false);
        guiGraphics.drawString(font, Component.literal(getNearbyPlatformHint()), left, top + 106, 0x7FBF7F, false);

        renderProjectorLabels(guiGraphics, left, top + 108);

        int rowsTop = getRowsTop(top);
        for (int i = 0; i < messageBoxes.size(); i++) {
            guiGraphics.drawString(font, Component.literal("Row " + (i + 1)), left, rowsTop + i * 24 - 12, LABEL_COLOR, false);
        }
    }

    protected void save() {
        LongAVLTreeSet platformIds = parsePlatformIds(platformIdsBox.getValue());
        if (platformIds == null) {
            return;
        }

        String[] updatedMessages = new String[messageBoxes.size()];
        boolean[] updatedRowHidden = new boolean[rowHiddenBoxes.size()];
        for (int i = 0; i < messageBoxes.size(); i++) {
            updatedMessages[i] = messageBoxes.get(i).getValue();
            updatedRowHidden[i] = rowHiddenBoxes.get(i).selected();
        }

        sendSavePayload(
                blockPos,
                updatedMessages,
                updatedRowHidden,
                hidePlatformNumberCheckbox.selected(),
                resolveCurrentPresetId(),
                platformIds,
                readProjectorState());
        onClose();
    }

    protected void sendSavePayload(
            BlockPos blockPos,
            String[] updatedMessages,
            boolean[] updatedRowHidden,
            boolean hidePlatformNumber,
            String presetId,
            LongAVLTreeSet platformIds,
            ProjectorState projectorState) {
        NeoForgeNetworking.sendToServer(new PidsSavePayload(
                blockPos,
                updatedMessages,
                updatedRowHidden,
                hidePlatformNumber,
                presetId,
                platformIds.toLongArray()));
    }

    private void updateSaveButtonState() {
        boolean presetSupported = isCurrentPresetSupported();
        if (saveButton != null) {
            saveButton.active = parsePlatformIds(platformIdsBox.getValue()) != null && presetSupported;
        }
        if (nearbyButton != null) {
            nearbyButton.active = !PidsPlatformResolver.findNearbyPlatforms(blockPos).isEmpty();
        }
        if (selectPlatformsButton != null) {
            selectPlatformsButton.active = true;
        }
    }

    private void renderPresetStatus(GuiGraphics guiGraphics, int left, int y) {
        PidsPresetCatalog.PresetDefinition preset = PidsPresetCatalog.getPreset(presetIdBox.getValue().trim());
        String presetId = presetIdBox.getValue().trim();
        if (preset == null) {
            if (!presetId.isEmpty()) {
                guiGraphics.drawString(font, Component.literal("Preset ID not found in current resource stack"), left, y, 0xD87070, false);
            }
            return;
        }

        if (!preset.scripted()) {
            guiGraphics.drawString(font, Component.literal("Built-in static preset ready"), left, y, 0x70B070, false);
        } else if (preset.usesNativeMvpRenderer()) {
            guiGraphics.drawString(font, Component.literal("Script preset currently uses native compatibility rendering"), left, y, 0x70B070, false);
        } else {
            guiGraphics.drawString(font, Component.literal("Script preset selected, but runtime script migration is incomplete"), left, y, 0xD87070, false);
        }
    }

    private boolean isCurrentPresetSupported() {
        return PidsPresetResolver.isKnownSupportedPreset(
                pidsType,
                presetIdBox.getValue().trim(),
                Minecraft.getInstance().getResourceManager());
    }

    private String resolveCurrentPresetId() {
        return PidsPresetResolver.resolvePresetId(
                pidsType,
                presetIdBox.getValue().trim(),
                PidsPresetResolver.getDefaultPresetIdForType(pidsType),
                Minecraft.getInstance().getResourceManager());
    }

    private static String joinPlatformIds(long[] platformIds) {
        if (platformIds.length == 0) {
            return "";
        }

        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < platformIds.length; i++) {
            if (i > 0) {
                builder.append(", ");
            }
            builder.append(platformIds[i]);
        }
        return builder.toString();
    }

    private static LongAVLTreeSet parsePlatformIds(String value) {
        LongAVLTreeSet platformIds = new LongAVLTreeSet();
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return platformIds;
        }

        String[] parts = trimmed.split("[,\\s]+");
        try {
            for (String part : parts) {
                if (!part.isEmpty()) {
                    platformIds.add(Long.parseLong(part));
                }
            }
            return platformIds;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private void fillNearbyPlatforms() {
        LongAVLTreeSet nearbyPlatforms = PidsPlatformResolver.findNearbyPlatforms(blockPos);
        platformIdsBox.setValue(joinPlatformIds(nearbyPlatforms.toLongArray()));
        updateSaveButtonState();
    }

    private void openPlatformSelector() {
        minecraft.setScreen(new PidsPlatformSelectScreen(blockPos, currentPlatformIds(), this));
    }

    private void openPresetSelector() {
        minecraft.setScreen(new PidsPresetSelectScreen(blockPos, pidsType, presetIdBox.getValue().trim(), this));
    }

    private void openRenderCalibration() {
        minecraft.setScreen(new PidsRenderCalibrationScreen(pidsType, this));
    }

    private String getNearbyPlatformHint() {
        LongAVLTreeSet nearbyPlatforms = PidsPlatformResolver.findNearbyPlatforms(blockPos);
        if (nearbyPlatforms.isEmpty()) {
            return "Nearby: none";
        }

        StringBuilder builder = new StringBuilder("Nearby: ");
        LongIterator iterator = nearbyPlatforms.iterator();
        int count = 0;
        while (iterator.hasNext() && count < 3) {
            if (count > 0) {
                builder.append(" | ");
            }
            builder.append(PidsPlatformResolver.describePlatform(iterator.nextLong()));
            count++;
        }
        if (iterator.hasNext()) {
            builder.append(" ...");
        }
        return builder.toString();
    }

    private LongAVLTreeSet currentPlatformIds() {
        LongAVLTreeSet parsed = parsePlatformIds(platformIdsBox.getValue());
        return parsed == null ? new LongAVLTreeSet(initialPlatformIds) : parsed;
    }

    protected boolean hasProjectorControls() {
        return false;
    }

    protected ProjectorState initialProjectorState() {
        return ProjectorState.DEFAULT;
    }

    private int getTop() {
        int projectorHeight = hasProjectorControls() ? 72 : 0;
        int calibrationHeight = PidsRenderCalibrationFeature.isEnabled() ? 14 : 0;
        return Math.max(24, height / 2 - 100 - customMessages.length * 12 - projectorHeight / 2 - calibrationHeight);
    }

    private int getRowsTop(int top) {
        return top + (hasProjectorControls() ? 192 : 120);
    }

    private void initProjectorControls(int left, int projectorTop) {
        if (!hasProjectorControls()) {
            return;
        }

        ProjectorState state = initialProjectorState();
        offsetXBox = addProjectorBox(left, projectorTop + 12, state.offsetX());
        offsetYBox = addProjectorBox(left + 68, projectorTop + 12, state.offsetY());
        offsetZBox = addProjectorBox(left + 136, projectorTop + 12, state.offsetZ());
        rotateXBox = addProjectorBox(left, projectorTop + 36, state.rotateX());
        rotateYBox = addProjectorBox(left + 68, projectorTop + 36, state.rotateY());
        rotateZBox = addProjectorBox(left + 136, projectorTop + 36, state.rotateZ());
        scaleBox = addProjectorBox(left, projectorTop + 60, state.scale());
    }

    private void renderProjectorLabels(GuiGraphics guiGraphics, int left, int projectorTop) {
        if (!hasProjectorControls()) {
            return;
        }

        guiGraphics.drawString(font, Component.literal("Projection Offset"), left, projectorTop, 0xA0A0A0, false);
        guiGraphics.drawString(font, Component.literal("X"), left, projectorTop + 24, 0x7F7F7F, false);
        guiGraphics.drawString(font, Component.literal("Y"), left + 68, projectorTop + 24, 0x7F7F7F, false);
        guiGraphics.drawString(font, Component.literal("Z"), left + 136, projectorTop + 24, 0x7F7F7F, false);
        guiGraphics.drawString(font, Component.literal("Rotation"), left, projectorTop + 48, 0xA0A0A0, false);
        guiGraphics.drawString(font, Component.literal("Pitch"), left, projectorTop + 72, 0x7F7F7F, false);
        guiGraphics.drawString(font, Component.literal("Yaw"), left + 68, projectorTop + 72, 0x7F7F7F, false);
        guiGraphics.drawString(font, Component.literal("Roll"), left + 136, projectorTop + 72, 0x7F7F7F, false);
        guiGraphics.drawString(font, Component.literal("Scale"), left, projectorTop + 96, 0xA0A0A0, false);
    }

    private EditBox addProjectorBox(int x, int y, double value) {
        EditBox box = new EditBox(font, x, y, 60, 20, Component.empty());
        box.setMaxLength(32);
        box.setValue(formatProjectorNumber(value));
        addRenderableWidget(box);
        return box;
    }

    private ProjectorState readProjectorState() {
        if (!hasProjectorControls()) {
            return ProjectorState.DEFAULT;
        }

        return new ProjectorState(
                parseDoubleOrDefault(offsetXBox, 0.0D),
                parseDoubleOrDefault(offsetYBox, 0.0D),
                parseDoubleOrDefault(offsetZBox, 0.0D),
                parseDoubleOrDefault(rotateXBox, 0.0D),
                parseDoubleOrDefault(rotateYBox, 0.0D),
                parseDoubleOrDefault(rotateZBox, 0.0D),
                Math.max(0.01D, parseDoubleOrDefault(scaleBox, 1.0D)));
    }

    private static double parseDoubleOrDefault(EditBox box, double defaultValue) {
        if (box == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(box.getValue().trim());
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }

    private static String formatProjectorNumber(double value) {
        if (Math.abs(value - Math.rint(value)) < 0.000001D) {
            return Long.toString(Math.round(value));
        }
        return Double.toString(value);
    }

    private ScreenState captureState() {
        String[] currentMessages = new String[messageBoxes.size()];
        boolean[] currentRowHidden = new boolean[rowHiddenBoxes.size()];
        for (int i = 0; i < messageBoxes.size(); i++) {
            currentMessages[i] = messageBoxes.get(i).getValue();
            currentRowHidden[i] = rowHiddenBoxes.get(i).selected();
        }

        return new ScreenState(
                pidsType,
                currentMessages,
                currentRowHidden,
                hidePlatformNumberCheckbox.selected(),
                presetIdBox.getValue(),
                currentPlatformIds().toLongArray(),
                title);
    }

    public static ScreenState captureState(Screen screen) {
        if (screen instanceof PidsConfigScreen pidsConfigScreen) {
            return pidsConfigScreen.captureState();
        }
        throw new IllegalArgumentException("Expected PidsConfigScreen return screen");
    }

    public static PidsConfigScreen createRestored(BlockPos blockPos, ScreenState state, long[] platformIdsOverride, String presetIdOverride) {
        return new PidsConfigScreen(
                state.title(),
                blockPos,
                state.pidsType(),
                state.customMessages(),
                state.rowHidden(),
                state.hidePlatformNumber(),
                presetIdOverride == null ? state.presetId() : presetIdOverride,
                platformIdsOverride == null ? state.platformIds() : platformIdsOverride);
    }

    protected record ProjectorState(
            double offsetX,
            double offsetY,
            double offsetZ,
            double rotateX,
            double rotateY,
            double rotateZ,
            double scale) {
        private static final ProjectorState DEFAULT = new ProjectorState(0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 0.0D, 1.0D);
    }

    public record ScreenState(
            String pidsType,
            String[] customMessages,
            boolean[] rowHidden,
            boolean hidePlatformNumber,
            String presetId,
            long[] platformIds,
            Component title) {
        public ScreenState {
            customMessages = customMessages.clone();
            rowHidden = rowHidden.clone();
            platformIds = platformIds.clone();
        }
    }

    private void drawPresetPreview(GuiGraphics guiGraphics, int x, int y, int width, int height) {
        PidsPresetCatalog.PresetDefinition preset = PidsPresetCatalog.getPreset(presetIdBox.getValue().trim());
        guiGraphics.fill(x - 1, y - 1, x + width + 1, y + height + 1, 0xFF404040);
        if (preset == null || preset.thumbnail() == null) {
            guiGraphics.fill(x, y, x + width, y + height, 0xFF202020);
            guiGraphics.drawCenteredString(font, Component.literal("No Preview"), x + width / 2, y + height / 2 - 4, 0xA0A0A0);
            return;
        }
        guiGraphics.blit(preset.thumbnail(), x, y, 0, 0.0F, 0.0F, width, height, width, height);
    }
}
