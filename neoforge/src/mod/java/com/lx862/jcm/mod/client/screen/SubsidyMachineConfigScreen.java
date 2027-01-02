package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.networking.NeoForgeNetworking;
import com.lx862.jcm.mod.networking.payload.SubsidyMachineSavePayload;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class SubsidyMachineConfigScreen extends BlockConfigListScreen {
    private static final int MAX_SUBSIDY_AMOUNT = 50_000;
    private static final int MAX_COOLDOWN = 1_200;

    private String subsidyAmountText;
    private String cooldownText;
    private EditBox subsidyAmountBox;
    private EditBox cooldownBox;

    public SubsidyMachineConfigScreen(BlockPos blockPos, int subsidyAmount, int cooldown) {
        super(Component.translatable("block.jsblock.subsidy_machine"), blockPos);
        this.subsidyAmountText = String.valueOf(subsidyAmount);
        this.cooldownText = String.valueOf(cooldown);
    }

    @Override
    protected void addConfigEntries() {
        Component priceLabel = Component.translatable("gui.jsblock.subsidy_machine.price");
        subsidyAmountBox = new EditBox(font, 0, 0, 60, 20, priceLabel);
        subsidyAmountBox.setMaxLength(8);
        subsidyAmountBox.setHint(Component.translatable("gui.jsblock.subsidy_machine.currency"));
        subsidyAmountBox.setValue(subsidyAmountText);
        subsidyAmountBox.setResponder(value -> {
            subsidyAmountText = value;
            updateSaveButtonState();
        });
        addRenderableWidget(subsidyAmountBox);

        Component cooldownLabel = Component.translatable("gui.jsblock.subsidy_machine.cooldown");
        cooldownBox = new EditBox(font, 0, 0, 60, 20, cooldownLabel);
        cooldownBox.setMaxLength(8);
        cooldownBox.setValue(cooldownText);
        cooldownBox.setResponder(value -> {
            cooldownText = value;
            updateSaveButtonState();
        });
        addRenderableWidget(cooldownBox);

        listView.addEntry(priceLabel, subsidyAmountBox);
        listView.addEntry(cooldownLabel, cooldownBox);
        setInitialFocus(subsidyAmountBox);
    }

    @Override
    protected boolean canSave() {
        boolean amountValid = parseBoundedInt(subsidyAmountText, MAX_SUBSIDY_AMOUNT) != null;
        boolean cooldownValid = parseBoundedInt(cooldownText, MAX_COOLDOWN) != null;
        if (subsidyAmountBox != null) {
            subsidyAmountBox.setTextColor(amountValid ? 0xE0E0E0 : 0xFF7777);
        }
        if (cooldownBox != null) {
            cooldownBox.setTextColor(cooldownValid ? 0xE0E0E0 : 0xFF7777);
        }
        return amountValid && cooldownValid;
    }

    @Override
    protected void onSave() {
        Integer subsidyAmount = parseBoundedInt(subsidyAmountText, MAX_SUBSIDY_AMOUNT);
        Integer cooldown = parseBoundedInt(cooldownText, MAX_COOLDOWN);
        if (subsidyAmount != null && cooldown != null) {
            NeoForgeNetworking.sendToServer(new SubsidyMachineSavePayload(blockPos, subsidyAmount, cooldown));
        }
    }

    private static Integer parseBoundedInt(String value, int max) {
        if (value == null) {
            return null;
        }
        try {
            int parsed = Integer.parseInt(value.trim());
            return parsed < 0 || parsed > max ? null : parsed;
        } catch (NumberFormatException ignored) {
            return null;
        }
    }
}
