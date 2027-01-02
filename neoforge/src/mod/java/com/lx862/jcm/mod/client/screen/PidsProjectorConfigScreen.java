package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.PidsProjectorSavePayload;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class PidsProjectorConfigScreen extends PidsConfigScreen {
    private String offsetXText;
    private String offsetYText;
    private String offsetZText;
    private String rotateXText;
    private String rotateYText;
    private String rotateZText;
    private String scaleText;

    private EditBox xBox;
    private EditBox yBox;
    private EditBox zBox;
    private EditBox rotateXBox;
    private EditBox rotateYBox;
    private EditBox rotateZBox;
    private EditBox scaleBox;

    public PidsProjectorConfigScreen(
            Component title,
            BlockPos blockPos,
            String pidsType,
            String[] customMessages,
            boolean[] rowHidden,
            boolean hidePlatformNumber,
            String presetId,
            long[] platformIds,
            double offsetX,
            double offsetY,
            double offsetZ,
            double rotateX,
            double rotateY,
            double rotateZ,
            double scale) {
        super(title, blockPos, pidsType, customMessages, rowHidden, hidePlatformNumber, presetId, platformIds);
        this.offsetXText = formatNumber(offsetX);
        this.offsetYText = formatNumber(offsetY);
        this.offsetZText = formatNumber(offsetZ);
        this.rotateXText = formatNumber(rotateX);
        this.rotateYText = formatNumber(rotateY);
        this.rotateZText = formatNumber(rotateZ);
        this.scaleText = formatNumber(scale);
    }

    @Override
    protected void addConfigEntries() {
        xBox = createNumericBox(44, offsetXText, value -> offsetXText = value);
        yBox = createNumericBox(44, offsetYText, value -> offsetYText = value);
        zBox = createNumericBox(44, offsetZText, value -> offsetZText = value);

        rotateXBox = createNumericBox(44, rotateXText, value -> rotateXText = value);
        rotateYBox = createNumericBox(44, rotateYText, value -> rotateYText = value);
        rotateZBox = createNumericBox(44, rotateZText, value -> rotateZText = value);

        scaleBox = createNumericBox(60, scaleText, value -> scaleText = value);

        listView.addCategory(Component.translatable("gui.jsblock.pids.listview.category.projection"));
        listView.addEntryGroup(
                Component.translatable("gui.jsblock.pids.listview.widget.position"),
                List.of(xBox, yBox, zBox),
                4);
        listView.addEntryGroup(
                Component.translatable("gui.jsblock.pids.listview.widget.rotate"),
                List.of(rotateXBox, rotateYBox, rotateZBox),
                4);
        listView.addEntry(
                Component.translatable("gui.jsblock.pids.listview.widget.scale"),
                scaleBox);
        listView.addCategory(Component.translatable("gui.jsblock.pids.listview.category.pids"));

        super.addConfigEntries();
    }

    @Override
    protected boolean canSave() {
        boolean valid = true;
        valid &= validateBox(xBox, -1000.0, 1000.0, false);
        valid &= validateBox(yBox, -1000.0, 1000.0, false);
        valid &= validateBox(zBox, -1000.0, 1000.0, false);
        valid &= validateBox(rotateXBox, -359.0, 360.0, false);
        valid &= validateBox(rotateYBox, -359.0, 360.0, false);
        valid &= validateBox(rotateZBox, -359.0, 360.0, false);
        valid &= validateBox(scaleBox, 0.0, 30.0, true);
        return valid;
    }

    @Override
    protected void onSave() {
        double offsetX = clamp(parseDoubleOrDefault(offsetXText, 0.0), -1000.0, 1000.0);
        double offsetY = clamp(parseDoubleOrDefault(offsetYText, 0.0), -1000.0, 1000.0);
        double offsetZ = clamp(parseDoubleOrDefault(offsetZText, 0.0), -1000.0, 1000.0);
        double rotateX = clamp(parseDoubleOrDefault(rotateXText, 0.0), -359.0, 360.0);
        double rotateY = clamp(parseDoubleOrDefault(rotateYText, 0.0), -359.0, 360.0);
        double rotateZ = clamp(parseDoubleOrDefault(rotateZText, 0.0), -359.0, 360.0);
        double scale = Math.max(0.01, clamp(parseDoubleOrDefault(scaleText, 1.0), 0.0, 30.0));

        NeoForgeNetworking.sendToServer(new PidsProjectorSavePayload(
                blockPos,
                customMessages,
                rowHidden,
                hidePlatformNumber,
                resolveCurrentPresetId(),
                filteredPlatforms.toLongArray(),
                offsetX,
                offsetY,
                offsetZ,
                rotateX,
                rotateY,
                rotateZ,
                scale));
    }

    private EditBox createNumericBox(int width, String initialValue, Consumer<String> onChange) {
        EditBox box = new EditBox(font, 0, 0, width, 20, Component.empty());
        box.setMaxLength(32);
        box.setValue(initialValue);
        box.setResponder(value -> {
            onChange.accept(value);
            updateSaveButtonState();
        });
        addRenderableWidget(box);
        return box;
    }

    private static boolean validateBox(EditBox box, double min, double max, boolean strictlyPositive) {
        if (box == null) {
            return true;
        }
        double value = parseDoubleOrDefault(box.getValue(), Double.NaN);
        boolean valid = Double.isFinite(value)
                && value >= min
                && value <= max
                && (!strictlyPositive || value > 0.0);
        box.setTextColor(valid ? 0xE0E0E0 : 0xFF7777);
        return valid;
    }

    private static double parseDoubleOrDefault(String text, double defaultValue) {
        if (text == null) {
            return defaultValue;
        }
        try {
            return Double.parseDouble(text.trim());
        } catch (NumberFormatException ignored) {
            return defaultValue;
        }
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String formatNumber(double value) {
        if (value == Math.rint(value) && Math.abs(value) < Long.MAX_VALUE) {
            return Long.toString(Math.round(value));
        }
        return Double.toString(value);
    }
}
