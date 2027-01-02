package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.OperatorButtonSavePayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.mtr.registry.Items;

public final class OperatorButtonConfigScreen extends BlockConfigScreen {
    private static final int KEY_BUTTON_SIZE = 50;
    private static final int KEY_BUTTON_GAP = 10;

    private final boolean[] keyRequirements;
    private final List<KeyToggleButton> keyButtons = new ArrayList<>();

    public OperatorButtonConfigScreen(BlockPos blockPos, boolean[] keyRequirements) {
        super(Component.translatable("block.jsblock.operator_button"), blockPos);
        this.keyRequirements = keyRequirements.clone();
    }

    @Override
    protected void init() {
        keyButtons.clear();

        int centerX = width / 2;
        int contentWidth = getContentWidth();
        int startX = (width - contentWidth) / 2;
        int startY = (int) (height / 2.5F);

        int count = Math.min(keyRequirements.length, 4);
        int rowWidth = count * KEY_BUTTON_SIZE + Math.max(0, count - 1) * KEY_BUTTON_GAP;
        int rowStartX = centerX - rowWidth / 2;
        int rowY = startY - KEY_BUTTON_SIZE / 2;

        for (int i = 0; i < count; i++) {
            final int keyIndex = i;
            KeySpec spec = getKeySpec(keyIndex);
            int buttonX = rowStartX + i * (KEY_BUTTON_SIZE + KEY_BUTTON_GAP);
            KeyToggleButton toggleButton = new KeyToggleButton(
                    spec,
                    keyRequirements[keyIndex],
                    buttonX,
                    rowY,
                    KEY_BUTTON_SIZE,
                    KEY_BUTTON_SIZE,
                    button -> {
                        KeyToggleButton self = (KeyToggleButton) button;
                        self.toggle();
                        keyRequirements[keyIndex] = self.isAllowed();
                    });
            keyButtons.add(addRenderableWidget(toggleButton));
        }

        addBottomButtons(startX, height - 40, contentWidth);
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int startY = (int) (height / 2.5F);
        MutableComponent allowedKeyText = Component.translatable("gui.jsblock.operator_button.keys_title")
                .withStyle(ChatFormatting.UNDERLINE);
        guiGraphics.pose().pushPose();
        guiGraphics.pose().translate(width / 2.0, startY - 45, 0);
        guiGraphics.pose().scale(1.5F, 1.5F, 1.0F);
        guiGraphics.drawCenteredString(font, allowedKeyText, 0, 0, 0xFFFFFFFF);
        guiGraphics.pose().popPose();

        KeyToggleButton hovered = null;
        for (KeyToggleButton button : keyButtons) {
            if (button.isHovered()) {
                hovered = button;
                break;
            }
        }

        if (hovered != null) {
            KeySpec spec = hovered.spec;
            MutableComponent prefix = hovered.isAllowed()
                    ? Component.literal("✔ ").withStyle(ChatFormatting.DARK_GREEN)
                    : Component.literal("✗ ").withStyle(ChatFormatting.DARK_RED);
            MutableComponent itemText = spec.item().getDescription().copy().withStyle(ChatFormatting.WHITE);

            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(width / 2.0, startY + 40, 0);
            guiGraphics.pose().scale(1.5F, 1.5F, 1.0F);
            guiGraphics.drawCenteredString(font, prefix.append(itemText), 0, 0, 0xFFFFFFFF);
            guiGraphics.pose().popPose();

            int infoY = startY + 60;
            guiGraphics.drawCenteredString(
                    font,
                    Component.translatable("gui.jsblock.operator_button.key.drivable")
                            .withStyle(ChatFormatting.YELLOW)
                            .append(booleanText(spec.canDrive())),
                    width / 2,
                    infoY,
                    0xFFFFFFFF);
            guiGraphics.drawCenteredString(
                    font,
                    Component.translatable("gui.jsblock.operator_button.key.door")
                            .withStyle(ChatFormatting.YELLOW)
                            .append(booleanText(spec.canOpenDoors())),
                    width / 2,
                    infoY + 10,
                    0xFFFFFFFF);
            guiGraphics.drawCenteredString(
                    font,
                    Component.translatable("gui.jsblock.operator_button.key.board")
                            .withStyle(ChatFormatting.YELLOW)
                            .append(booleanText(spec.canBoardAnyVehicle())),
                    width / 2,
                    infoY + 20,
                    0xFFFFFFFF);
        }
    }

    @Override
    protected void onSave() {
        NeoForgeNetworking.sendToServer(new OperatorButtonSavePayload(blockPos, keyRequirements));
    }

    private static MutableComponent booleanText(boolean value) {
        return Component.translatable(value ? "gui.yes" : "gui.no")
                .withStyle(value ? ChatFormatting.GREEN : ChatFormatting.RED);
    }

    private static KeySpec getKeySpec(int index) {
        return switch (index) {
            case 0 -> new KeySpec(Items.BASIC_DRIVER_KEY.get(), true, false, false);
            case 1 -> new KeySpec(Items.GUARD_KEY.get(), false, true, false);
            case 2 -> new KeySpec(Items.ADVANCED_DRIVER_KEY.get(), true, true, false);
            default -> new KeySpec(Items.CREATIVE_DRIVER_KEY.get(), true, true, true);
        };
    }

    private record KeySpec(Item item, boolean canDrive, boolean canOpenDoors, boolean canBoardAnyVehicle) {
    }

    private static final class KeyToggleButton extends Button {
        private static final int SELECTED_COLOR = 0xFF00FF00;
        private static final int DESELECTED_COLOR = 0xFFFF0000;

        private final KeySpec spec;
        private final ItemStack iconStack;
        private boolean allowed;

        private KeyToggleButton(
                KeySpec spec,
                boolean allowed,
                int x,
                int y,
                int width,
                int height,
                OnPress onPress) {
            super(x, y, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
            this.spec = spec;
            this.iconStack = new ItemStack(spec.item());
            this.allowed = allowed;
        }

        private void toggle() {
            this.allowed = !this.allowed;
        }

        private boolean isAllowed() {
            return allowed;
        }

        @Override
        protected void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
            super.renderWidget(guiGraphics, mouseX, mouseY, partialTick);

            guiGraphics.pose().pushPose();
            guiGraphics.pose().translate(getX() + (getWidth() - 32) / 2.0, getY() + (getHeight() - 32) / 2.0, 0);
            guiGraphics.pose().scale(2.0F, 2.0F, 1.0F);
            guiGraphics.renderItem(iconStack, 0, 0);
            guiGraphics.pose().popPose();

            int borderColor = allowed ? SELECTED_COLOR : DESELECTED_COLOR;
            guiGraphics.fill(getX(), getY(), getX() + getWidth(), getY() + 1, borderColor);
            guiGraphics.fill(getX(), getY() + getHeight() - 1, getX() + getWidth(), getY() + getHeight(), borderColor);
            guiGraphics.fill(getX(), getY(), getX() + 1, getY() + getHeight(), borderColor);
            guiGraphics.fill(getX() + getWidth() - 1, getY(), getX() + getWidth(), getY() + getHeight(), borderColor);
        }
    }
}
