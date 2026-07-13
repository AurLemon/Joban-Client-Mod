package com.lx862.jcm.mod.client;

import com.lx862.jcm.mod.client.screen.ButterflyLightConfigScreen;
import com.lx862.jcm.mod.client.screen.ClassicEnquiryScreen;
import com.lx862.jcm.mod.client.screen.FareSaverConfigScreen;
import com.lx862.jcm.mod.client.screen.OperatorButtonConfigScreen;
import com.lx862.jcm.mod.client.screen.PidsConfigScreen;
import com.lx862.jcm.mod.client.screen.PidsProjectorConfigScreen;
import com.lx862.jcm.mod.client.screen.SoundLooperConfigScreen;
import com.lx862.jcm.mod.client.screen.SubsidyMachineConfigScreen;
import com.lx862.jcm.mod.data.TransactionEntry;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;

public final class JCMClientScreens {
    private JCMClientScreens() {
    }

    public static void register() {
    }

    public static void openButterflyLight(BlockPos blockPos, int secondsToBlink) {
        Minecraft.getInstance().setScreen(new ButterflyLightConfigScreen(blockPos, secondsToBlink));
    }

    public static void openClassicEnquiry(BlockPos blockPos, List<TransactionEntry> entries, int remainingBalance) {
        Minecraft.getInstance().setScreen(new ClassicEnquiryScreen(blockPos, entries, remainingBalance));
    }

    public static void openFareSaver(BlockPos blockPos, String prefix, int discount) {
        Minecraft.getInstance().setScreen(new FareSaverConfigScreen(blockPos, prefix, discount));
    }

    public static void openOperatorButton(BlockPos blockPos, boolean[] keyRequirements) {
        Minecraft.getInstance().setScreen(new OperatorButtonConfigScreen(blockPos, keyRequirements));
    }

    public static void openPidsConfig(
            BlockPos blockPos,
            String pidsType,
            String[] customMessages,
            boolean[] rowHidden,
            boolean hidePlatformNumber,
            String presetId,
            long[] platformIds) {
        Component title = Component.translatable("block.jsblock." + pidsType);
        if (Minecraft.getInstance().level != null) {
            title = Minecraft.getInstance().level.getBlockState(blockPos).getBlock().getName();
        }
        Minecraft.getInstance().setScreen(new PidsConfigScreen(title, blockPos, pidsType, customMessages, rowHidden, hidePlatformNumber, presetId, platformIds));
    }

    public static void openPidsProjectorConfig(
            BlockPos blockPos,
            String pidsType,
            String[] customMessages,
            boolean[] rowHidden,
            boolean hidePlatformNumber,
            String presetId,
            long[] platformIds,
            double offsetX,
            double offsetY,
            double offsetZ,
            double rotateX,
            double rotateY,
            double rotateZ,
            double scale) {
        Component title = Component.translatable("block.jsblock.pids_projector");
        if (Minecraft.getInstance().level != null) {
            title = Minecraft.getInstance().level.getBlockState(blockPos).getBlock().getName();
        }
        Minecraft.getInstance().setScreen(new PidsProjectorConfigScreen(
                title,
                blockPos,
                pidsType,
                customMessages,
                rowHidden,
                hidePlatformNumber,
                presetId,
                platformIds,
                offsetX,
                offsetY,
                offsetZ,
                rotateX,
                rotateY,
                rotateZ,
                scale));
    }

    public static void openSoundLooper(
            BlockPos blockPos,
            BlockPos corner1,
            BlockPos corner2,
            String soundId,
            int soundCategory,
            int repeatTick,
            float volume,
            boolean needRedstone,
            boolean limitRange) {
        Minecraft.getInstance().setScreen(new SoundLooperConfigScreen(
                blockPos,
                corner1,
                corner2,
                soundId,
                soundCategory,
                repeatTick,
                volume,
                needRedstone,
                limitRange));
    }

    public static void openSubsidyMachine(BlockPos blockPos, int subsidyAmount, int cooldown) {
        Minecraft.getInstance().setScreen(new SubsidyMachineConfigScreen(blockPos, subsidyAmount, cooldown));
    }
}
