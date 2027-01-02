package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.FareSaverSavePayload;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class FareSaverConfigScreen extends BlockConfigListScreen {
    private String prefixText;
    private String discountText;
    private EditBox prefixBox;
    private EditBox discountBox;

    public FareSaverConfigScreen(BlockPos blockPos, String prefix, int discount) {
        super(Component.translatable("block.jsblock.fare_saver"), blockPos);
        this.prefixText = prefix == null ? "" : prefix;
        this.discountText = String.valueOf(discount);
    }

    @Override
    protected void addConfigEntries() {
        Component prefixLabel = Component.translatable("gui.jsblock.faresaver.prefix");
        prefixBox = new EditBox(font, 0, 0, 60, 20, prefixLabel);
        prefixBox.setMaxLength(4);
        prefixBox.setHint(Component.literal("$"));
        prefixBox.setValue(prefixText);
        prefixBox.setResponder(value -> {
            prefixText = value;
            updateSaveButtonState();
        });
        addRenderableWidget(prefixBox);

        Component discountLabel = Component.translatable("gui.jsblock.faresaver.discount");
        discountBox = new EditBox(font, 0, 0, 60, 20, discountLabel);
        discountBox.setMaxLength(10);
        discountBox.setValue(discountText);
        discountBox.setResponder(value -> {
            discountText = value;
            updateSaveButtonState();
        });
        addRenderableWidget(discountBox);

        listView.addEntry(prefixLabel, prefixBox);
        listView.addEntry(discountLabel, discountBox);
        setInitialFocus(prefixBox);
    }

    @Override
    protected boolean canSave() {
        boolean valid = parseDiscount(discountText) != null;
        if (discountBox != null) {
            discountBox.setTextColor(valid ? 0xE0E0E0 : 0xFF7777);
        }
        return valid;
    }

    @Override
    protected void onSave() {
        Integer discount = parseDiscount(discountText);
        if (discount == null) {
            return;
        }
        String prefix = prefixText == null ? "" : prefixText.trim();
        NeoForgeNetworking.sendToServer(new FareSaverSavePayload(blockPos, prefix.isEmpty() ? "$" : prefix, discount));
    }

    private static Integer parseDiscount(String value) {
        if (value == null) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed < 0 || parsed > FareSaverSavePayload.MAX_DISCOUNT ? null : parsed;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
