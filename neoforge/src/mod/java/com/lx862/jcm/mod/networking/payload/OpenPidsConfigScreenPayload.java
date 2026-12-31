package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenPidsConfigScreenPayload(
        BlockPos blockPos,
        String pidsType,
        String[] customMessages,
        boolean[] rowHidden,
        boolean hidePlatformNumber,
        String presetId,
        long[] platformIds) implements CustomPacketPayload {
    public static final Type<OpenPidsConfigScreenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "open_pids_config_screen"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenPidsConfigScreenPayload> STREAM_CODEC =
            StreamCodec.ofMember(OpenPidsConfigScreenPayload::write, OpenPidsConfigScreenPayload::read);

    public OpenPidsConfigScreenPayload {
        customMessages = customMessages.clone();
        rowHidden = rowHidden.clone();
        platformIds = platformIds.clone();
    }

    @Override
    public Type<OpenPidsConfigScreenPayload> type() {
        return TYPE;
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(blockPos);
        buffer.writeUtf(pidsType);
        buffer.writeVarInt(customMessages.length);
        for (String customMessage : customMessages) {
            buffer.writeUtf(customMessage == null ? "" : customMessage);
        }

        buffer.writeVarInt(rowHidden.length);
        for (boolean hidden : rowHidden) {
            buffer.writeBoolean(hidden);
        }

        buffer.writeBoolean(hidePlatformNumber);
        buffer.writeUtf(presetId);
        buffer.writeVarInt(platformIds.length);
        for (long platformId : platformIds) {
            buffer.writeVarLong(platformId);
        }
    }

    private static OpenPidsConfigScreenPayload read(RegistryFriendlyByteBuf buffer) {
        BlockPos blockPos = buffer.readBlockPos();
        String pidsType = buffer.readUtf();
        String[] customMessages = new String[PayloadCounts.rows(buffer)];
        for (int i = 0; i < customMessages.length; i++) {
            customMessages[i] = buffer.readUtf();
        }

        boolean[] rowHidden = new boolean[PayloadCounts.rows(buffer)];
        for (int i = 0; i < rowHidden.length; i++) {
            rowHidden[i] = buffer.readBoolean();
        }

        boolean hidePlatformNumber = buffer.readBoolean();
        String presetId = buffer.readUtf();
        long[] platformIds = new long[PayloadCounts.read(buffer)];
        for (int i = 0; i < platformIds.length; i++) {
            platformIds[i] = buffer.readVarLong();
        }

        return new OpenPidsConfigScreenPayload(blockPos, pidsType, customMessages, rowHidden, hidePlatformNumber, presetId, platformIds);
    }
}
