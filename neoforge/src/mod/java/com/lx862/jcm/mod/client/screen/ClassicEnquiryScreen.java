package com.lx862.jcm.mod.client.screen;

import com.lx862.jcm.mod.data.TransactionEntry;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class ClassicEnquiryScreen extends Screen {
    private static final int DISPLAYED_ENTRIES = 10;
    private static final SimpleDateFormat DATE_FORMAT = new SimpleDateFormat("dd/MM/yyyy");
    private static final SimpleDateFormat DATETIME_FORMAT = new SimpleDateFormat("dd/MM/yyyy HH:mm");

    private final BlockPos blockPos;
    private final List<TransactionEntry> entries;
    private final int remainingBalance;

    public ClassicEnquiryScreen(BlockPos blockPos, List<TransactionEntry> entries, int remainingBalance) {
        super(Component.translatable("block.jsblock.mtr_enquiry_machine"));
        this.blockPos = blockPos;
        this.entries = List.copyOf(entries);
        this.remainingBalance = remainingBalance;
    }

    @Override
    protected void init() {
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> onClose())
                .pos(width / 2 - 100, height - 30)
                .size(200, 20)
                .build());
    }

    @Override
    public void render(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);

        int left = width / 2 - 140;
        int top = 24;
        guiGraphics.drawCenteredString(font, title, width / 2, top, 0xFFFFFF);
        guiGraphics.drawString(font, Component.translatable("gui.jsblock.enquiry_screen.balance", formatBalance(remainingBalance)), left, top + 24, 0xFFFFFF, false);

        int renderY = top + 52;
        int entryCount = Math.min(DISPLAYED_ENTRIES, entries.size());
        for (int i = 0; i < entryCount; i++) {
            TransactionEntry entry = entries.get(i);
            guiGraphics.drawString(font, DATETIME_FORMAT.format(new Date(entry.time())), left, renderY, 0xE0E0E0, false);
            guiGraphics.drawString(font, entry.source(), left + 98, renderY, 0xE0E0E0, false);
            String amountText = formatAmount(entry.amount());
            int amountWidth = font.width(amountText);
            guiGraphics.drawString(font, amountText, width / 2 + 136 - amountWidth, renderY, 0xE0E0E0, false);
            renderY += 12;
        }

        long lastAddValueTime = 0;
        for (TransactionEntry entry : entries) {
            if (entry.amount() > 0 && entry.time() > lastAddValueTime) {
                lastAddValueTime = entry.time();
            }
        }

        if (lastAddValueTime != 0) {
            guiGraphics.drawString(
                    font,
                    Component.translatable("gui.jsblock.enquiry_screen.add_balance", DATE_FORMAT.format(new Date(lastAddValueTime))),
                    left,
                    height - 48,
                    0xFFFFFF,
                    false);
        }
    }

    private static String formatBalance(int balance) {
        return balance >= 0 ? "$" + balance : "-$" + Math.abs(balance);
    }

    private static String formatAmount(long amount) {
        if (amount > 0) {
            return "+$" + (double) amount;
        }
        if (amount < 0) {
            return "-$" + (double) -amount;
        }
        return "$0.0";
    }
}
