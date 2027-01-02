package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.ButterflyLightSavePayload;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class ButterflyLightConfigScreen extends BlockConfigListScreen {
    private static final int MAX_SECONDS = 100_000;

    private String secondsText;
    private EditBox secondsBox;

    public ButterflyLightConfigScreen(BlockPos blockPos, int secondsToBlink) {
        super(Component.translatable("block.jsblock.butterfly_light"), blockPos);
        this.secondsText = String.valueOf(secondsToBlink);
    }

    @Override
    protected void addConfigEntries() {
        Component label = Component.translatable("gui.jsblock.butterfly_light.countdown");
        secondsBox = new EditBox(font, 0, 0, 60, 20, label);
        secondsBox.setMaxLength(8);
        secondsBox.setValue(secondsText);
        secondsBox.setResponder(value -> {
            secondsText = value;
            updateSaveButtonState();
        });
        addRenderableWidget(secondsBox);
        listView.addEntry(label, secondsBox);
        setInitialFocus(secondsBox);
    }

    @Override
    protected boolean canSave() {
        boolean valid = parseSeconds(secondsText) != null;
        if (secondsBox != null) {
            secondsBox.setTextColor(valid ? 0xE0E0E0 : 0xFF7777);
        }
        return valid;
    }

    @Override
    protected void onSave() {
        Integer secondsToBlink = parseSeconds(secondsText);
        if (secondsToBlink != null) {
            NeoForgeNetworking.sendToServer(new ButterflyLightSavePayload(blockPos, secondsToBlink));
        }
    }

    private static Integer parseSeconds(String value) {
        if (value == null) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed < 0 || parsed > MAX_SECONDS ? null : parsed;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
