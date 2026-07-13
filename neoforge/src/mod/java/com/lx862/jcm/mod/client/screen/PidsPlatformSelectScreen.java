package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.util.PidsPlatformResolver;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongIterator;

public final class PidsPlatformSelectScreen extends Screen {
    private final BlockPos blockPos;
    private final Screen returnScreen;
    private final LongAVLTreeSet initialSelection;
    private final LongAVLTreeSet availablePlatforms;
    private final List<Long> optionPlatformIds = new ArrayList<>();
    private final List<Checkbox> checkboxes = new ArrayList<>();

    public PidsPlatformSelectScreen(BlockPos blockPos, LongAVLTreeSet selectedPlatformIds, Screen returnScreen) {
        super(Component.literal("Select Platforms"));
        this.blockPos = blockPos;
        this.returnScreen = returnScreen;
        this.initialSelection = new LongAVLTreeSet(selectedPlatformIds);
        this.availablePlatforms = PidsPlatformResolver.getSelectablePlatforms(blockPos, selectedPlatformIds);
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int top = Math.max(24, height / 2 - 86 - availablePlatforms.size() * 12);

        checkboxes.clear();
        optionPlatformIds.clear();

        LongIterator iterator = availablePlatforms.iterator();
        int index = 0;
        while (iterator.hasNext()) {
            long platformId = iterator.nextLong();
            optionPlatformIds.add(platformId);
            Checkbox checkbox = Checkbox.builder(Component.literal(PidsPlatformResolver.describePlatform(platformId)), font)
                    .pos(centerX - 130, top + 22 + index * 24)
                    .selected(initialSelection.contains(platformId))
                    .build();
            checkboxes.add(addRenderableWidget(checkbox));
            index++;
        }

        int buttonsTop = top + 34 + optionPlatformIds.size() * 24;
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> closeToReturnScreen())
                .pos(centerX - 130, buttonsTop)
                .size(120, 20)
                .build());

        addRenderableWidget(Button.builder(Component.literal("Apply"), button -> applySelection())
                .pos(centerX + 10, buttonsTop)
                .size(120, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = width / 2;
        int top = Math.max(24, height / 2 - 86 - availablePlatforms.size() * 12);
        guiGraphics.drawCenteredString(font, title, centerX, top - 18, 0xFFFFFF);
        guiGraphics.drawString(font, Component.literal("Nearby platforms plus current selection"), centerX - 130, top - 2, 0xA0A0A0, false);
        if (optionPlatformIds.isEmpty()) {
            guiGraphics.drawString(font, Component.literal("No nearby platforms found."), centerX - 130, top + 24, 0xD08080, false);
        }
    }

    @Override
    public void onClose() {
        closeToReturnScreen();
    }

    private void applySelection() {
        LongAVLTreeSet selectedPlatforms = new LongAVLTreeSet();
        for (int i = 0; i < checkboxes.size(); i++) {
            if (checkboxes.get(i).selected()) {
                selectedPlatforms.add(optionPlatformIds.get(i));
            }
        }

        Minecraft.getInstance().setScreen(PidsConfigScreen.createRestored(
                blockPos,
                PidsConfigScreen.captureState(returnScreen),
                selectedPlatforms.toLongArray(),
                null));
    }

    private void closeToReturnScreen() {
        Minecraft.getInstance().setScreen(PidsConfigScreen.createRestored(
                blockPos,
                PidsConfigScreen.captureState(returnScreen),
                null,
                null));
    }
}
