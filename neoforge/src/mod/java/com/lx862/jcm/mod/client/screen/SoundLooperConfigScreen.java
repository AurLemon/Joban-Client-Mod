package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.blockentity.SoundLooperBlockEntity;
import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.SoundLooperSavePayload;
import java.util.Locale;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class SoundLooperConfigScreen extends Screen {
    private final BlockPos blockPos;
    private final BlockPos initialCorner1;
    private final BlockPos initialCorner2;
    private final String initialSoundId;
    private final int initialSoundCategory;
    private final int initialRepeatTick;
    private final float initialVolume;
    private final boolean initialNeedRedstone;
    private final boolean initialLimitRange;

    private EditBox soundIdBox;
    private EditBox repeatTickBox;
    private EditBox volumeBox;
    private EditBox corner1Box;
    private EditBox corner2Box;
    private Checkbox needRedstoneCheckbox;
    private Checkbox limitRangeCheckbox;
    private Button categoryButton;
    private Button saveButton;
    private int soundCategory;
    private boolean lastLimitRangeSelected;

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
        super(Component.translatable("block.jsblock.sound_looper"));
        this.blockPos = blockPos;
        this.initialCorner1 = corner1;
        this.initialCorner2 = corner2;
        this.initialSoundId = soundId;
        this.initialSoundCategory = soundCategory;
        this.initialRepeatTick = repeatTick;
        this.initialVolume = volume;
        this.initialNeedRedstone = needRedstone;
        this.initialLimitRange = limitRange;
        this.soundCategory = Math.floorMod(soundCategory, SoundLooperBlockEntity.SOURCE_LIST.length);
        this.lastLimitRangeSelected = limitRange;
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int left = centerX - 100;
        int top = height / 2 - 96;

        soundIdBox = addEditBox(left, top, 200, Component.translatable("gui.jsblock.sound_looper.listview.title.sound_id"), initialSoundId);
        repeatTickBox = addEditBox(left, top + 32, 96, Component.translatable("gui.jsblock.sound_looper.listview.title.repeat_tick"), String.valueOf(initialRepeatTick));
        volumeBox = addEditBox(left + 104, top + 32, 96, Component.translatable("gui.jsblock.sound_looper.listview.title.sound_volume"), String.valueOf(Math.round(initialVolume * 100)));

        categoryButton = addRenderableWidget(Button.builder(getSoundCategoryLabel(), button -> cycleSoundCategory())
                .pos(left, top + 64)
                .size(200, 20)
                .build());

        needRedstoneCheckbox = addRenderableWidget(Checkbox.builder(Component.translatable("gui.jsblock.sound_looper.listview.title.need_redstone"), font)
                .pos(left, top + 86)
                .selected(initialNeedRedstone)
                .build());

        limitRangeCheckbox = addRenderableWidget(Checkbox.builder(Component.translatable("gui.jsblock.sound_looper.listview.title.limit_range"), font)
                .pos(left, top + 106)
                .selected(initialLimitRange)
                .build());

        corner1Box = addEditBox(left, top + 138, 200, Component.translatable("gui.jsblock.sound_looper.listview.title.pos1"), formatBlockPos(initialCorner1));
        corner2Box = addEditBox(left, top + 170, 200, Component.translatable("gui.jsblock.sound_looper.listview.title.pos2"), formatBlockPos(initialCorner2));

        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .pos(left, top + 192)
                .size(96, 20)
                .build());

        saveButton = addRenderableWidget(Button.builder(Component.translatable("gui.jsblock.block_config.save"), button -> save())
                .pos(left + 104, top + 192)
                .size(96, 20)
                .build());

        setInitialFocus(soundIdBox);
        updateRangeInputs();
        updateSaveButtonState();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        if (limitRangeCheckbox.selected() != lastLimitRangeSelected) {
            lastLimitRangeSelected = limitRangeCheckbox.selected();
            updateRangeInputs();
        }
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = width / 2;
        int left = centerX - 100;
        int top = height / 2 - 96;
        guiGraphics.drawCenteredString(font, title, centerX, top - 22, 0xFFFFFF);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.sound_looper.listview.title.sound_id"), left, top - 11, 0xA0A0A0, false);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.sound_looper.listview.title.repeat_tick"), left, top + 21, 0xA0A0A0, false);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.sound_looper.listview.title.sound_volume"), left + 104, top + 21, 0xA0A0A0, false);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.sound_looper.listview.title.sound_category"), left, top + 53, 0xA0A0A0, false);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.sound_looper.listview.title.pos1"), left, top + 127, 0xA0A0A0, false);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.sound_looper.listview.title.pos2"), left, top + 159, 0xA0A0A0, false);
    }

    private EditBox addEditBox(int x, int y, int width, Component message, String value) {
        EditBox editBox = new EditBox(font, x, y, width, 20, message);
        // Vanilla defaults to 32 characters. Preserve longer IDs loaded from existing worlds.
        editBox.setMaxLength(Math.max(100, value.length()));
        editBox.setValue(value);
        editBox.setResponder(ignored -> updateSaveButtonState());
        addRenderableWidget(editBox);
        return editBox;
    }

    private void cycleSoundCategory() {
        soundCategory = (soundCategory + 1) % SoundLooperBlockEntity.SOURCE_LIST.length;
        categoryButton.setMessage(getSoundCategoryLabel());
    }

    private Component getSoundCategoryLabel() {
        return Component.literal(SoundLooperBlockEntity.SOURCE_LIST[soundCategory].getName().toUpperCase(Locale.ROOT));
    }

    private void updateRangeInputs() {
        boolean enabled = limitRangeCheckbox.selected();
        corner1Box.active = enabled;
        corner1Box.setEditable(enabled);
        corner2Box.active = enabled;
        corner2Box.setEditable(enabled);
        updateSaveButtonState();
    }

    private void updateSaveButtonState() {
        String soundId = soundIdBox.getValue().trim();
        boolean valid = !soundId.isEmpty() && ResourceLocation.tryParse(soundId) != null
                && parsePositiveInt(repeatTickBox.getValue()) != null
                && parsePositiveFloat(volumeBox.getValue()) != null;

        if (valid && limitRangeCheckbox.selected()) {
            valid = parseBlockPos(corner1Box.getValue()) != null && parseBlockPos(corner2Box.getValue()) != null;
        }

        if (saveButton != null) {
            saveButton.active = valid;
        }
    }

    private void save() {
        Integer repeatTick = parsePositiveInt(repeatTickBox.getValue());
        Float volumePercent = parsePositiveFloat(volumeBox.getValue());
        if (repeatTick == null || volumePercent == null) {
            return;
        }

        BlockPos corner1 = initialCorner1;
        BlockPos corner2 = initialCorner2;
        if (limitRangeCheckbox.selected()) {
            corner1 = parseBlockPos(corner1Box.getValue());
            corner2 = parseBlockPos(corner2Box.getValue());
            if (corner1 == null || corner2 == null) {
                return;
            }
        }

        NeoForgeNetworking.sendToServer(new SoundLooperSavePayload(
                blockPos,
                corner1,
                corner2,
                soundIdBox.getValue().trim(),
                soundCategory,
                repeatTick,
                volumePercent / 100F,
                needRedstoneCheckbox.selected(),
                limitRangeCheckbox.selected()));
        onClose();
    }

    private static String formatBlockPos(BlockPos blockPos) {
        return blockPos.getX() + ", " + blockPos.getY() + ", " + blockPos.getZ();
    }

    private static Integer parsePositiveInt(String value) {
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed <= 0 ? null : parsed;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static Float parsePositiveFloat(String value) {
        try {
            float parsed = Float.parseFloat(value.trim());
            return Float.isFinite(parsed) && parsed > 0 && parsed <= 1600 ? parsed : null;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }

    private static BlockPos parseBlockPos(String value) {
        String[] parts = value.split(",");
        if (parts.length != 3) {
            return null;
        }

        try {
            int x = Integer.parseInt(parts[0].trim());
            int y = Integer.parseInt(parts[1].trim());
            int z = Integer.parseInt(parts[2].trim());
            return new BlockPos(x, y, z);
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
