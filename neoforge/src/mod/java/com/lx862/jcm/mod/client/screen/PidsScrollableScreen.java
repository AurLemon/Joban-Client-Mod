package com.lx862.jcm.mod.client.screen;

import net.minecraft.client.gui.ComponentPath;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/** Move the real widgets with their labels so hit testing and keyboard focus stay aligned. */
abstract class PidsScrollableScreen extends Screen {
    private int center;
    private int top;
    private int contentHeight;
    private int scroll;

    protected PidsScrollableScreen(Component title) {
        super(title);
    }

    protected final int startLayout(int contentHeight) {
        this.contentHeight = contentHeight;
        center = width / 2;
        top = centeredTop();
        scroll = 0;
        return top;
    }

    protected final int contentTop() {
        return top;
    }

    private int centeredTop() {
        return Math.max(24, (height - contentHeight + 18) / 2);
    }

    private int maxScroll() {
        return Math.max(0, centeredTop() + contentHeight + 6 - height);
    }

    @Override
    protected void repositionElements() {
        // Screen.init also calls this when returning from a selector. Keep all draft values.
        scroll = Math.clamp(scroll, 0, maxScroll());
        int newTop = centeredTop() - scroll;
        for (var child : children()) {
            if (child instanceof AbstractWidget widget) {
                widget.setPosition(widget.getX() + width / 2 - center, widget.getY() + newTop - top);
            }
        }
        center = width / 2;
        top = newTop;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
        if (maxScroll() == 0 || scrollY == 0) return super.mouseScrolled(mouseX, mouseY, scrollX, scrollY);
        scroll -= (int) Math.round(scrollY * 24);
        repositionElements();
        return true;
    }

    @Override
    protected void changeFocus(ComponentPath path) {
        super.changeFocus(path);
        if (getFocused() instanceof AbstractWidget widget) {
            if (widget.getY() < 16) scroll += widget.getY() - 16;
            else if (widget.getBottom() > height - 6) scroll += widget.getBottom() - height + 6;
            repositionElements();
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        super.render(graphics, mouseX, mouseY, partialTick);
        int range = maxScroll();
        if (range > 0) {
            int thumb = Math.max(12, height * height / (height + range));
            int y = (height - thumb) * scroll / range;
            graphics.fill(width - 5, y, width - 2, y + thumb, 0xB0FFFFFF);
        }
    }
}
