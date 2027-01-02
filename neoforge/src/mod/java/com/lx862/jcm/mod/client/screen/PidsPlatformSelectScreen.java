package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.util.PidsPlatformResolver;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.mtr.MTRClient;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Station;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongIterator;

public final class PidsPlatformSelectScreen extends JcmTitledScreen {
    private final BlockPos blockPos;
    private final PidsConfigScreen returnScreen;
    private final LongAVLTreeSet workingSelection;
    private final List<PlatformEntry> availablePlatforms;
    private final JcmListView listView = new JcmListView();
    private EditBox searchBox;
    private String searchQuery = "";

    public PidsPlatformSelectScreen(BlockPos blockPos, LongAVLTreeSet selectedPlatformIds, PidsConfigScreen returnScreen) {
        super(Component.translatable("gui.jsblock.pids_platform.title"));
        this.blockPos = blockPos;
        this.returnScreen = returnScreen;
        this.workingSelection = new LongAVLTreeSet(selectedPlatformIds);
        this.availablePlatforms = collectPlatforms(blockPos, selectedPlatformIds);
    }

    @Override
    protected Component getScreenSubtitle() {
        return buildBlockSubtitle(blockPos);
    }

    @Override
    protected void init() {
        int contentWidth = getContentWidth();
        int startX = (width - contentWidth) / 2;
        int searchStartY = TEXT_PADDING * 5;
        int listStartY = searchStartY + TEXT_PADDING * 3;
        int maxListHeight = Math.max(80, height - listStartY - BOTTOM_ROW_MARGIN * 2 - 20);
        int listViewHeight = Math.min(maxListHeight, (int) ((height - 60) * 0.72));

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
        for (PlatformEntry entry : availablePlatforms) {
            Checkbox checkbox = addRenderableWidget(Checkbox.builder(Component.empty(), font)
                    .selected(workingSelection.contains(entry.id()))
                    .onValueChange((cb, selected) -> {
                        if (selected) {
                            workingSelection.add(entry.id());
                        } else {
                            workingSelection.remove(entry.id());
                        }
                    })
                    .build());
            listView.addEntry(Component.literal(entry.label()), checkbox, JcmListView.DEFAULT_ROW_HEIGHT, null, entry.searchText());
        }
        listView.setSearchTerm(searchQuery);

        int bottomY = listStartY + listViewHeight + BOTTOM_ROW_MARGIN;
        int gap = 20;
        int buttonWidth = Math.max(60, (contentWidth - gap) / 2);
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> applyAndClose())
                .pos(startX, bottomY)
                .size(buttonWidth, 20)
                .build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> closeWithoutSaving())
                .pos(startX + contentWidth - buttonWidth, bottomY)
                .size(buttonWidth, 20)
                .build());

        setInitialFocus(searchBox);
    }

    @Override
    public void renderBackground(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        listView.renderBackgroundAndLabels(guiGraphics, font, mouseX, mouseY);
        if (listView.isEmpty()) {
            guiGraphics.drawCenteredString(
                    font,
                    Component.translatable("gui.jsblock.pids_platform.empty"),
                    listView.getX() + listView.getWidth() / 2,
                    listView.getY() + listView.getHeight() / 2 - font.lineHeight / 2,
                    0xFFB0B0B0);
        }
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

    private void applyAndClose() {
        returnScreen.setSelectedPlatforms(workingSelection);
        Minecraft.getInstance().setScreen(returnScreen);
    }

    private void closeWithoutSaving() {
        Minecraft.getInstance().setScreen(returnScreen);
    }

    @Override
    public void onClose() {
        closeWithoutSaving();
    }

    private static List<PlatformEntry> collectPlatforms(BlockPos blockPos, LongAVLTreeSet selectedPlatformIds) {
        Map<Long, Platform> byId = new LinkedHashMap<>();
        Station station = MTRClient.findStation(blockPos);
        boolean singleStation = station != null;

        if (station != null) {
            for (Platform platform : station.savedRails) {
                byId.put(platform.getId(), platform);
            }
        } else {
            LongAVLTreeSet nearby = PidsPlatformResolver.findNearbyPlatforms(blockPos);
            LongIterator iterator = nearby.iterator();
            while (iterator.hasNext()) {
                long id = iterator.nextLong();
                byId.put(id, PidsPlatformResolver.resolvePlatform(id));
            }
        }

        if (selectedPlatformIds != null) {
            LongIterator iterator = selectedPlatformIds.iterator();
            while (iterator.hasNext()) {
                long id = iterator.nextLong();
                byId.putIfAbsent(id, PidsPlatformResolver.resolvePlatform(id));
            }
        }

        List<PlatformEntry> entries = new ArrayList<>(byId.size());
        for (Map.Entry<Long, Platform> entry : byId.entrySet()) {
            long id = entry.getKey();
            Platform platform = entry.getValue();
            entries.add(buildEntry(id, platform, singleStation));
        }

        entries.sort(Comparator.comparing(PlatformEntry::sortName, String.CASE_INSENSITIVE_ORDER)
                .thenComparingLong(PlatformEntry::id));
        return entries;
    }

    private static PlatformEntry buildEntry(long id, Platform platform, boolean singleStation) {
        if (platform == null) {
            String fallback = "#" + id;
            return new PlatformEntry(id, fallback, fallback, Long.toString(id));
        }

        String rawPlatformName = platform.getName() == null ? "" : platform.getName().trim();
        String rawStationName = platform.getStationName() == null ? "" : formatStationName(platform.getStationName()).trim();

        String label;
        if (!singleStation && !rawStationName.isEmpty() && !rawPlatformName.isEmpty()) {
            label = rawStationName + " - " + rawPlatformName;
        } else if (!rawPlatformName.isEmpty()) {
            label = rawPlatformName;
        } else if (!rawStationName.isEmpty()) {
            label = rawStationName;
        } else {
            label = "#" + id;
        }

        String sortName = rawPlatformName.isEmpty() ? label : rawPlatformName;
        String searchText = label + " " + rawStationName + " " + rawPlatformName;
        return new PlatformEntry(id, label, sortName, searchText);
    }

    private record PlatformEntry(long id, String label, String sortName, String searchText) {
    }
}
