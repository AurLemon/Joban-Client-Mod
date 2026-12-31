package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record PidsSavePayload(
        BlockPos blockPos,
        String[] customMessages,
        boolean[] rowHidden,
        boolean hidePlatformNumber,
        String presetId,
        long[] platformIds) implements CustomPacketPayload {
    public static final Type<PidsSavePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "save_pids"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PidsSavePayload> STREAM_CODEC =
            StreamCodec.ofMember(PidsSavePayload::write, PidsSavePayload::read);

    public PidsSavePayload {
        customMessages = customMessages.clone();
        rowHidden = rowHidden.clone();
        platformIds = platformIds.clone();
    }

    @Override
    public Type<PidsSavePayload> type() {
        return TYPE;
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(blockPos);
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

    private static PidsSavePayload read(RegistryFriendlyByteBuf buffer) {
        BlockPos blockPos = buffer.readBlockPos();
        String[] customMessages = new String[PayloadCounts.rows(buffer)];
        for (int i = 0; i < customMessages.length; i++) {
            customMessages[i] = buffer.readUtf(100);
        }

        boolean[] rowHidden = new boolean[PayloadCounts.rows(buffer)];
        for (int i = 0; i < rowHidden.length; i++) {
            rowHidden[i] = buffer.readBoolean();
        }

        boolean hidePlatformNumber = buffer.readBoolean();
        String presetId = buffer.readUtf(128);
        long[] platformIds = new long[PayloadCounts.read(buffer, 128)];
        for (int i = 0; i < platformIds.length; i++) {
            platformIds[i] = buffer.readVarLong();
        }

        return new PidsSavePayload(blockPos, customMessages, rowHidden, hidePlatformNumber, presetId, platformIds);
    }
}
