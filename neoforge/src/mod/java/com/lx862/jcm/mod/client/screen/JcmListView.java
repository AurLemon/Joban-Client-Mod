package com.lx862.jcm.mod.client.screen;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

final class JcmListView {
    static final int ENTRY_PADDING = 5;
    static final int SCROLLBAR_WIDTH = 6;
    static final int DEFAULT_ROW_HEIGHT = 22;

    private final List<Row> allRows = new ArrayList<>();
    private final List<Row> visibleRows = new ArrayList<>();

    private int x;
    private int y;
    private int width;
    private int height;
    private double scroll;
    private boolean draggingScrollbar;
    private String searchTerm = "";

    void setBounds(int x, int y, int width, int height) {
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        refreshVisibleRows();
    }

    int getX() {
        return x;
    }

    int getY() {
        return y;
    }

    int getWidth() {
        return width;
    }

    int getHeight() {
        return height;
    }

    int getInnerWidth() {
        return Math.max(0, width - getScrollbarOffset() - ENTRY_PADDING * 2);
    }

    void clear() {
        allRows.clear();
        visibleRows.clear();
        scroll = 0;
        draggingScrollbar = false;
    }

    void setSearchTerm(String searchTerm) {
        this.searchTerm = searchTerm == null ? "" : searchTerm.strip();
        refreshVisibleRows();
    }

    void addCategory(Component title) {
        allRows.add(new CategoryRow(title, DEFAULT_ROW_HEIGHT));
        refreshVisibleRows();
    }

    void addEntry(Component title, AbstractWidget widget) {
        addEntry(title, List.of(widget), DEFAULT_ROW_HEIGHT, null, null);
    }

    void addEntry(Component title, AbstractWidget widget, int rowHeight, IconDrawer iconDrawer) {
        addEntry(title, List.of(widget), rowHeight, iconDrawer, null);
    }

    void addEntry(Component title, AbstractWidget widget, int rowHeight, IconDrawer iconDrawer, String extraSearchText) {
        addEntry(title, List.of(widget), rowHeight, iconDrawer, extraSearchText);
    }

    void addEntryGroup(Component title, List<? extends AbstractWidget> widgets, int gap) {
        allRows.add(new ContentRow(title, List.copyOf(widgets), gap, DEFAULT_ROW_HEIGHT, null, null, false));
        refreshVisibleRows();
    }

    void addFullWidthRow(List<? extends AbstractWidget> widgets, int gap) {
        allRows.add(new ContentRow(null, List.copyOf(widgets), gap, DEFAULT_ROW_HEIGHT, null, null, true));
        refreshVisibleRows();
    }

    private void addEntry(
            Component title,
            List<? extends AbstractWidget> widgets,
            int rowHeight,
            IconDrawer iconDrawer,
            String extraSearchText) {
        allRows.add(new ContentRow(title, List.copyOf(widgets), 4, rowHeight, iconDrawer, extraSearchText, false));
        refreshVisibleRows();
    }

    void refreshVisibleRows() {
        visibleRows.clear();
        String query = searchTerm.toLowerCase(Locale.ROOT);
        for (Row row : allRows) {
            if (row.matches(query)) {
                visibleRows.add(row);
            } else {
                row.setWidgetsVisible(false);
            }
        }
        setScroll(scroll);
    }

    boolean isEmpty() {
        return visibleRows.isEmpty();
    }

    int getContentHeight() {
        int total = 0;
        for (Row row : visibleRows) {
            total += row.height();
        }
        return total;
    }

    private boolean contentOverflowed() {
        return getContentHeight() > height;
    }

    private int getScrollbarOffset() {
        return contentOverflowed() ? SCROLLBAR_WIDTH : 0;
    }

    void setScroll(double newScroll) {
        int maxScroll = Math.max(0, getContentHeight() - height);
        if (newScroll <= 0 || maxScroll == 0) {
            scroll = 0;
        } else if (newScroll >= maxScroll) {
            scroll = maxScroll;
        } else {
            scroll = newScroll;
        }
        positionWidgets();
    }

    void positionWidgets() {
        int contentRight = x + width - getScrollbarOffset() - ENTRY_PADDING;
        int curY = y - (int) scroll;
        for (Row row : visibleRows) {
            row.layout(x, curY, contentRight, y, y + height);
            curY += row.height();
        }
    }

    void renderBackgroundAndLabels(GuiGraphics guiGraphics, Font font, int mouseX, int mouseY) {
        guiGraphics.fill(x, y, x + width, y + height, 0x4F4C4C4C);

        int contentWidth = width - getScrollbarOffset();
        guiGraphics.enableScissor(x, y, x + contentWidth, y + height);
        int curY = y - (int) scroll;
        for (Row row : visibleRows) {
            int rowHeight = row.height();
            if (curY + rowHeight >= y && curY <= y + height) {
                row.render(guiGraphics, font, x, curY, contentWidth);
            }
            curY += rowHeight;
        }
        guiGraphics.disableScissor();

        renderScrollbar(guiGraphics, mouseX, mouseY);
    }

    private void renderScrollbar(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        if (!contentOverflowed()) {
            return;
        }

        int fullHeight = getContentHeight();
        int visibleHeight = height;
        int barHeight = Math.max(12, (int) (visibleHeight * ((double) visibleHeight / fullHeight)));
        double progress = scroll / (fullHeight - visibleHeight);
        int barY = y + (int) Math.round(progress * (visibleHeight - barHeight));
        int barX = x + width - SCROLLBAR_WIDTH;
        boolean hovered = isOverScrollbar(mouseX, mouseY);

        guiGraphics.fill(barX, barY, barX + SCROLLBAR_WIDTH, barY + barHeight, hovered ? 0xFFFFFFFF : 0xFFC0C0C0);
        guiGraphics.fill(barX + SCROLLBAR_WIDTH - 1, barY, barX + SCROLLBAR_WIDTH, barY + barHeight, 0xFF808080);
        guiGraphics.fill(barX, barY + barHeight - 1, barX + SCROLLBAR_WIDTH, barY + barHeight, 0xFF808080);
    }

    boolean mouseScrolled(double mouseX, double mouseY, double scrollY) {
        if (!contentOverflowed() || scrollY == 0) {
            return false;
        }
        if (mouseX < x || mouseX > x + width || mouseY < y || mouseY > y + height) {
            return false;
        }
        double oldScroll = scroll;
        setScroll(scroll - scrollY * 15.0);
        return oldScroll != scroll;
    }

    boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (button == 0 && isOverScrollbar(mouseX, mouseY)) {
            draggingScrollbar = true;
            return true;
        }
        draggingScrollbar = false;
        return false;
    }

    boolean mouseReleased(int button) {
        if (button == 0 && draggingScrollbar) {
            draggingScrollbar = false;
            return true;
        }
        return false;
    }

    boolean mouseDragged(int button, double dragY) {
        if (button != 0 || !draggingScrollbar || !contentOverflowed()) {
            return false;
        }
        int fullHeight = getContentHeight();
        int barHeight = Math.max(12, (int) (height * ((double) height / fullHeight)));
        double track = Math.max(1, height - barHeight);
        double remaining = fullHeight - height;
        setScroll(scroll + dragY * (remaining / track));
        return true;
    }

    boolean keyPressed(int keyCode) {
        if (!contentOverflowed()) {
            return false;
        }
        if (keyCode == GLFW.GLFW_KEY_UP) {
            double old = scroll;
            setScroll(scroll - 15.0);
            return old != scroll;
        }
        if (keyCode == GLFW.GLFW_KEY_DOWN) {
            double old = scroll;
            setScroll(scroll + 15.0);
            return old != scroll;
        }
        return false;
    }

    private boolean isOverScrollbar(double mouseX, double mouseY) {
        if (!contentOverflowed()) {
            return false;
        }
        int barStartX = x + width - SCROLLBAR_WIDTH;
        return mouseX >= barStartX && mouseX <= x + width && mouseY >= y && mouseY <= y + height;
    }

    @FunctionalInterface
    interface IconDrawer {
        void draw(GuiGraphics guiGraphics, int x, int y, int width, int height);
    }

    private interface Row {
        int height();

        boolean matches(String lowerQuery);

        void layout(int listX, int rowY, int contentRight, int clipTop, int clipBottom);

        void setWidgetsVisible(boolean visible);

        void render(GuiGraphics guiGraphics, Font font, int rowX, int rowY, int rowWidth);
    }

    private record CategoryRow(Component title, int height) implements Row {
        @Override
        public boolean matches(String lowerQuery) {
            return lowerQuery.isEmpty() || title.getString().toLowerCase(Locale.ROOT).contains(lowerQuery);
        }

        @Override
        public void layout(int listX, int rowY, int contentRight, int clipTop, int clipBottom) {
        }

        @Override
        public void setWidgetsVisible(boolean visible) {
        }

        @Override
        public void render(GuiGraphics guiGraphics, Font font, int rowX, int rowY, int rowWidth) {
            guiGraphics.fill(rowX, rowY, rowX + rowWidth, rowY + height, 0x99999999);
            guiGraphics.drawCenteredString(font, title, rowX + rowWidth / 2, rowY + (height - font.lineHeight) / 2, 0xFFFFFFFF);
        }
    }

    private record ContentRow(
            Component title,
            List<AbstractWidget> widgets,
            int gap,
            int height,
            IconDrawer iconDrawer,
            String extraSearchText,
            boolean fullWidth) implements Row {

        @Override
        public boolean matches(String lowerQuery) {
            if (lowerQuery.isEmpty()) {
                return true;
            }
            if (title != null && title.getString().toLowerCase(Locale.ROOT).contains(lowerQuery)) {
                return true;
            }
            return extraSearchText != null && extraSearchText.toLowerCase(Locale.ROOT).contains(lowerQuery);
        }

        @Override
        public void layout(int listX, int rowY, int contentRight, int clipTop, int clipBottom) {
            if (widgets.isEmpty()) {
                return;
            }
            if (fullWidth) {
                int curX = listX + ENTRY_PADDING;
                for (AbstractWidget widget : widgets) {
                    int wy = rowY + (height - widget.getHeight()) / 2;
                    widget.setPosition(curX, wy);
                    widget.visible = wy >= clipTop && wy + widget.getHeight() <= clipBottom;
                    curX += widget.getWidth() + gap;
                }
                return;
            }

            int totalWidth = 0;
            for (int i = 0; i < widgets.size(); i++) {
                totalWidth += widgets.get(i).getWidth();
                if (i > 0) {
                    totalWidth += gap;
                }
            }
            int curX = contentRight - totalWidth;
            for (AbstractWidget widget : widgets) {
                int wy = rowY + (height - widget.getHeight()) / 2;
                widget.setPosition(curX, wy);
                widget.visible = wy >= clipTop && wy + widget.getHeight() <= clipBottom;
                curX += widget.getWidth() + gap;
            }
        }

        @Override
        public void setWidgetsVisible(boolean visible) {
            for (AbstractWidget widget : widgets) {
                widget.visible = visible;
            }
        }

        @Override
        public void render(GuiGraphics guiGraphics, Font font, int rowX, int rowY, int rowWidth) {
            if (title == null) {
                return;
            }
            int iconSize = iconDrawer != null ? height - ENTRY_PADDING : 0;
            int widgetsWidth = 0;
            boolean anyActive = widgets.isEmpty();
            for (int i = 0; i < widgets.size(); i++) {
                AbstractWidget widget = widgets.get(i);
                widgetsWidth += widget.getWidth();
                if (i > 0) {
                    widgetsWidth += gap;
                }
                if (widget.active) {
                    anyActive = true;
                }
            }

            int textX = rowX + ENTRY_PADDING;
            if (iconDrawer != null) {
                iconDrawer.draw(guiGraphics, textX, rowY + (height - iconSize) / 2, iconSize, iconSize);
                textX += iconSize + ENTRY_PADDING;
            }

            int maxTextWidth = Math.max(0, rowWidth - (textX - rowX) - widgetsWidth - ENTRY_PADDING * 2);
            int textY = rowY + (height - font.lineHeight) / 2;
            int color = anyActive ? 0xFFFFFFFF : 0xFF888888;
            String raw = title.getString();
            String fitted = font.width(raw) > maxTextWidth ? font.plainSubstrByWidth(raw, maxTextWidth) : raw;
            guiGraphics.drawString(font, fitted, textX, textY, color, true);
        }
    }
}
