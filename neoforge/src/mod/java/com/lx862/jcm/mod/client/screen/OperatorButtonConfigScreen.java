package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.OperatorButtonSavePayload;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Checkbox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.mtr.registry.Items;

public final class OperatorButtonConfigScreen extends Screen {
    private final BlockPos blockPos;
    private final boolean[] keyRequirements;
    private final List<Checkbox> checkboxes = new ArrayList<>();

    public OperatorButtonConfigScreen(BlockPos blockPos, boolean[] keyRequirements) {
        super(Component.translatable("block.jsblock.operator_button"));
        this.blockPos = blockPos;
        this.keyRequirements = keyRequirements.clone();
    }

    @Override
    protected void init() {
        int centerX = width / 2;
        int top = height / 2 - 58;

        checkboxes.clear();
        for (int i = 0; i < keyRequirements.length; i++) {
            Checkbox checkbox = Checkbox.builder(getKeyLabel(i), font)
                    .pos(centerX - 100, top + i * 24)
                    .selected(keyRequirements[i])
                    .build();
            checkboxes.add(addRenderableWidget(checkbox));
        }

        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .pos(centerX - 100, top + keyRequirements.length * 24 + 18)
                .size(96, 20)
                .build());

        addRenderableWidget(Button.builder(Component.translatable("gui.jsblock.block_config.save"), button -> save())
                .pos(centerX + 4, top + keyRequirements.length * 24 + 18)
                .size(96, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int centerX = width / 2;
        int top = height / 2 - 58;
        guiGraphics.drawCenteredString(font, title, centerX, top - 20, 0xFFFFFF);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.operator_button.keys_title"), centerX - 100, top - 8, 0xA0A0A0, false);
    }

    private void save() {
        for (int i = 0; i < checkboxes.size(); i++) {
            keyRequirements[i] = checkboxes.get(i).selected();
        }

        NeoForgeNetworking.sendToServer(new OperatorButtonSavePayload(blockPos, keyRequirements));
        onClose();
    }

    private static Component getKeyLabel(int index) {
        return switch (index) {
            case 0 -> Items.BASIC_DRIVER_KEY.get().getDescription();
            case 1 -> Items.GUARD_KEY.get().getDescription();
            case 2 -> Items.ADVANCED_DRIVER_KEY.get().getDescription();
            case 3 -> Items.CREATIVE_DRIVER_KEY.get().getDescription();
            default -> Component.literal("Key " + index);
        };
    }
}
