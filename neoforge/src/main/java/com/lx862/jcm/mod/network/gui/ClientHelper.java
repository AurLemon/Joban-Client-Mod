package com.lx862.jcm.mod.network.gui;

import com.lx862.jcm.mod.data.EnquiryScreenType;
import com.lx862.jcm.mod.data.TransactionEntry;
import org.mtr.mapping.holder.BlockPos;

import java.util.List;

/**
 * Because Network Packet class is shared between Client and Server, they must not contain any client code
 * This serves as an abstraction to perform client-specific operation.
 */
public final class ClientHelper {

    public static void openButterflyLightScreen(BlockPos blockPos, int secondsToBlink) {
	}

	public static void openFareSaverGUIScreen(BlockPos blockPos, String prefix, int discount) {
	}

	public static void openPIDSGUIScreen(BlockPos blockPos, String[] customMessages, boolean[] rowHidden, boolean hidePlatformNumber, String presetId) {
	}

	public static void openPIDSProjectorGUIScreen(BlockPos blockPos, String[] customMessages, boolean[] rowHidden, boolean hidePlatformNumber, String presetId, double x, double y, double z, double rotateX, double rotateY, double rotateZ, double scale) {
	}

	public static void openSoundLooperGUIScreen(BlockPos blockPos, BlockPos corner1, BlockPos corner2, String soundId, int soundCategory, float soundVolume, int interval, boolean needRedstone, boolean limitRange) {
	}

	public static void openSubsidyMachineGUIScreen(BlockPos blockPos, int pricePerUse,int cooldown) {
	}

	public static void openOperatorButtonGUIScreen(BlockPos blockPos, boolean[] keyRequirements) {
	}

	public static void openEnquiryScreen(EnquiryScreenType type, BlockPos pos, List<TransactionEntry> entries, int remainingBalance) {
	}
}
