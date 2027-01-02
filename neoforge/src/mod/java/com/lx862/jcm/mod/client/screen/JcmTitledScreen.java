package com.lx862.jcm.mod.client.screen;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import org.mtr.MTRClient;
import org.mtr.core.data.Station;
import org.mtr.data.IGui;

abstract class JcmTitledScreen extends Screen {
    static final int TEXT_PADDING = 10;
    static final int TITLE_SCALE = 2;
    static final int MAX_CONTENT_WIDTH = 400;
    static final int BOTTOM_ROW_MARGIN = 6;

    protected JcmTitledScreen(Component title) {
        super(title);
    }

    protected int getContentWidth() {
        return Math.min((int) (width * 0.75), MAX_CONTENT_WIDTH);
    }

    protected Component getScreenTitle() {
        return title;
    }

    protected Component getScreenSubtitle() {
        return Component.empty();
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        drawTitle(guiGraphics);
        drawSubtitle(guiGraphics);
    }

    private void drawTitle(GuiGraphics guiGraphics) {
        Component titleText = getScreenTitle();
        int textWidth = font.width(titleText);
        float maxUnscaledWidth = width / (float) TITLE_SCALE;
        float fitScale = textWidth > maxUnscaledWidth && textWidth > 0 ? maxUnscaledWidth / textWidth : 1.0F;
        float scale = TITLE_SCALE * fitScale;

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(width / 2.0, TEXT_PADDING, 0);
        guiGraphics.pose().scale(scale, scale, 1.0F);
        guiGraphics.drawCenteredString(font, titleText, 0, 0, 0xFFFFFFFF);
        guiGraphics.pose().popPose();
    }

    private void drawSubtitle(GuiGraphics guiGraphics) {
        Component subtitleText = getScreenSubtitle();
        if (subtitleText == null || subtitleText.getString().isEmpty()) {
            return;
        }
        int textWidth = font.width(subtitleText);
        float fitScale = textWidth > width - 8 && textWidth > 0 ? (width - 8.0F) / textWidth : 1.0F;

        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(width / 2.0, font.lineHeight * TITLE_SCALE + TEXT_PADDING * 1.5, 0);
        if (fitScale < 1.0F) {
            guiGraphics.pose().scale(fitScale, fitScale, 1.0F);
        }
        guiGraphics.drawCenteredString(font, subtitleText, 0, 0, 0xFFFFFFFF);
        guiGraphics.pose().popPose();
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }

    static Component buildBlockSubtitle(BlockPos blockPos) {
        Station atStation = MTRClient.findStation(blockPos);
        if (atStation != null) {
            return Component.translatable(
                    "gui.jsblock.block_config.subtitle_with_station",
                    blockPos.getX(),
                    blockPos.getY(),
                    blockPos.getZ(),
                    formatStationName(atStation.getName()));
        }
        return Component.translatable(
                "gui.jsblock.block_config.subtitle",
                blockPos.getX(),
                blockPos.getY(),
                blockPos.getZ());
    }

    static String formatStationName(String rawName) {
        return IGui.textOrUntitled(rawName == null ? "" : rawName).replace("|", " ");
    }
}
