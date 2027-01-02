package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.blockentity.SoundLooperBlockEntity;
import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.SoundLooperSavePayload;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class SoundLooperConfigScreen extends BlockConfigListScreen {
    private final BlockPos initialCorner1;
    private final BlockPos initialCorner2;

    private String soundIdText;
    private int soundCategory;
    private String repeatTickText;
    private String volumeText;
    private boolean needRedstone;
    private boolean limitRange;
    private String corner1XText;
    private String corner1YText;
    private String corner1ZText;
    private String corner2XText;
    private String corner2YText;
    private String corner2ZText;

    private Button categoryButton;
    private EditBox soundIdBox;
    private EditBox volumeBox;
    private EditBox repeatTickBox;
    private EditBox corner1XBox;
    private EditBox corner1YBox;
    private EditBox corner1ZBox;
    private EditBox corner2XBox;
    private EditBox corner2YBox;
    private EditBox corner2ZBox;

    public SoundLooperConfigScreen(
            BlockPos blockPos,
            BlockPos corner1,
            BlockPos corner2,
            String soundId,
            int soundCategory,
            int repeatTick,
            float volume,
            boolean needRedstone,
            boolean limitRange) {
        super(Component.translatable("block.jsblock.sound_looper"), blockPos);
        this.initialCorner1 = corner1;
        this.initialCorner2 = corner2;
        this.soundIdText = soundId == null ? "" : soundId;
        this.soundCategory = Math.floorMod(soundCategory, SoundLooperBlockEntity.SOURCE_LIST.length);
        this.repeatTickText = String.valueOf(repeatTick);
        this.volumeText = String.valueOf(Math.round(volume * 100));
        this.needRedstone = needRedstone;
        this.limitRange = limitRange;
        this.corner1XText = String.valueOf(corner1.getX());
        this.corner1YText = String.valueOf(corner1.getY());
        this.corner1ZText = String.valueOf(corner1.getZ());
        this.corner2XText = String.valueOf(corner2.getX());
        this.corner2YText = String.valueOf(corner2.getY());
        this.corner2ZText = String.valueOf(corner2.getZ());
    }

    @Override
    protected void addConfigEntries() {
        categoryButton = addRenderableWidget(Button.builder(getSoundCategoryLabel(), button -> cycleSoundCategory())
                .size(60, 20)
                .build());

        Component soundIdLabel = Component.translatable("gui.jsblock.sound_looper.listview.title.sound_id");
        soundIdBox = new EditBox(font, 0, 0, 120, 20, soundIdLabel);
        soundIdBox.setMaxLength(Math.max(100, soundIdText.length()));
        soundIdBox.setHint(Component.literal("mtr:ticket_barrier"));
        soundIdBox.setValue(soundIdText);
        soundIdBox.setResponder(value -> {
            soundIdText = value;
            updateSaveButtonState();
        });
        addRenderableWidget(soundIdBox);

        volumeBox = createNumericBox(60, volumeText, value -> volumeText = value);
        repeatTickBox = createNumericBox(60, repeatTickText, value -> repeatTickText = value);

        Checkbox needRedstoneCheckbox = addRenderableWidget(Checkbox.builder(Component.empty(), font)
                .selected(needRedstone)
                .onValueChange((cb, selected) -> needRedstone = selected)
                .build());

        Checkbox limitRangeCheckbox = addRenderableWidget(Checkbox.builder(Component.empty(), font)
                .selected(limitRange)
                .onValueChange((cb, selected) -> {
                    limitRange = selected;
                    updateRangeInputs();
                })
                .build());

        corner1XBox = createNumericBox(44, corner1XText, value -> corner1XText = value);
        corner1YBox = createNumericBox(44, corner1YText, value -> corner1YText = value);
        corner1ZBox = createNumericBox(44, corner1ZText, value -> corner1ZText = value);

        corner2XBox = createNumericBox(44, corner2XText, value -> corner2XText = value);
        corner2YBox = createNumericBox(44, corner2YText, value -> corner2YText = value);
        corner2ZBox = createNumericBox(44, corner2ZText, value -> corner2ZText = value);

        listView.addEntry(Component.translatable("gui.jsblock.sound_looper.listview.title.sound_category"), categoryButton);
        listView.addEntry(soundIdLabel, soundIdBox);
        listView.addEntry(Component.translatable("gui.jsblock.sound_looper.listview.title.sound_volume"), volumeBox);
        listView.addEntry(Component.translatable("gui.jsblock.sound_looper.listview.title.repeat_tick"), repeatTickBox);
        listView.addEntry(Component.translatable("gui.jsblock.sound_looper.listview.title.need_redstone"), needRedstoneCheckbox);
        listView.addEntry(Component.translatable("gui.jsblock.sound_looper.listview.title.limit_range"), limitRangeCheckbox);
        listView.addEntryGroup(
                Component.translatable("gui.jsblock.sound_looper.listview.title.pos1"),
                List.of(corner1XBox, corner1YBox, corner1ZBox),
                4);
        listView.addEntryGroup(
                Component.translatable("gui.jsblock.sound_looper.listview.title.pos2"),
                List.of(corner2XBox, corner2YBox, corner2ZBox),
                4);

        updateRangeInputs();
        setInitialFocus(soundIdBox);
    }

    private EditBox createNumericBox(int width, String value, Consumer<String> onChange) {
        EditBox box = new EditBox(font, 0, 0, width, 20, Component.empty());
        box.setMaxLength(16);
        box.setValue(value);
        box.setResponder(next -> {
            onChange.accept(next);
            updateSaveButtonState();
        });
        addRenderableWidget(box);
        return box;
    }

    private void cycleSoundCategory() {
        soundCategory = (soundCategory + 1) % SoundLooperBlockEntity.SOURCE_LIST.length;
        if (categoryButton != null) {
            categoryButton.setMessage(getSoundCategoryLabel());
        }
    }

    private Component getSoundCategoryLabel() {
        String categoryName = SoundLooperBlockEntity.SOURCE_LIST[soundCategory].getName();
        return Component.translatableWithFallback("soundCategory." + categoryName, categoryName);
    }

    private void updateRangeInputs() {
        for (EditBox box : List.of(corner1XBox, corner1YBox, corner1ZBox, corner2XBox, corner2YBox, corner2ZBox)) {
            if (box != null) {
                box.active = limitRange;
                box.setEditable(limitRange);
            }
        }
        updateSaveButtonState();
    }

    @Override
    protected boolean canSave() {
        String soundId = soundIdText == null ? "" : soundIdText.trim();
        boolean soundValid = !soundId.isEmpty() && ResourceLocation.tryParse(soundId) != null;
        boolean repeatValid = parsePositiveInt(repeatTickText) != null;
        boolean volumeValid = parsePositiveFloat(volumeText) != null;

        if (soundIdBox != null) {
            soundIdBox.setTextColor(soundValid ? 0xE0E0E0 : 0xFF7777);
        }
        if (repeatTickBox != null) {
            repeatTickBox.setTextColor(repeatValid ? 0xE0E0E0 : 0xFF7777);
        }
        if (volumeBox != null) {
            volumeBox.setTextColor(volumeValid ? 0xE0E0E0 : 0xFF7777);
        }

        boolean coordsValid = true;
        if (limitRange) {
            coordsValid &= validateCoordBox(corner1XBox, corner1XText);
            coordsValid &= validateCoordBox(corner1YBox, corner1YText);
            coordsValid &= validateCoordBox(corner1ZBox, corner1ZText);
            coordsValid &= validateCoordBox(corner2XBox, corner2XText);
            coordsValid &= validateCoordBox(corner2YBox, corner2YText);
            coordsValid &= validateCoordBox(corner2ZBox, corner2ZText);
        } else {
            for (EditBox box : List.of(corner1XBox, corner1YBox, corner1ZBox, corner2XBox, corner2YBox, corner2ZBox)) {
                if (box != null) {
                    box.setTextColor(0xE0E0E0);
                }
            }
        }

        return soundValid && repeatValid && volumeValid && coordsValid;
    }

    @Override
    protected void onSave() {
        Integer repeatTick = parsePositiveInt(repeatTickText);
        Float volumePercent = parsePositiveFloat(volumeText);
        if (repeatTick == null || volumePercent == null) {
            return;
        }

        BlockPos corner1 = initialCorner1;
        BlockPos corner2 = initialCorner2;
        if (limitRange) {
            Integer x1 = parseInt(corner1XText);
            Integer y1 = parseInt(corner1YText);
            Integer z1 = parseInt(corner1ZText);
            Integer x2 = parseInt(corner2XText);
            Integer y2 = parseInt(corner2YText);
            Integer z2 = parseInt(corner2ZText);
            if (x1 == null || y1 == null || z1 == null || x2 == null || y2 == null || z2 == null) {
                return;
            }
            corner1 = new BlockPos(x1, y1, z1);
            corner2 = new BlockPos(x2, y2, z2);
        }

        NeoForgeNetworking.sendToServer(new SoundLooperSavePayload(
                blockPos,
                corner1,
                corner2,
                soundIdText.trim(),
                soundCategory,
                repeatTick,
                volumePercent / 100F,
                needRedstone,
                limitRange));
    }

    private static boolean validateCoordBox(EditBox box, String text) {
        boolean valid = parseInt(text) != null;
        if (box != null) {
            box.setTextColor(valid ? 0xE0E0E0 : 0xFF7777);
        }
        return valid;
    }

    private static Integer parseInt(String value) {
        if (value == null) {
            return null;
        }
        try {
            return Integer.parseInt(value.trim());
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Integer parsePositiveInt(String value) {
        Integer parsed = parseInt(value);
        return parsed == null || parsed <= 0 ? null : parsed;
    }

    private static Float parsePositiveFloat(String value) {
        if (value == null) {
            return null;
        }
        try {
            float parsed = Float.parseFloat(value.trim());
            return Float.isFinite(parsed) && parsed > 0 && parsed <= 1600 ? parsed : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
