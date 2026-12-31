package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record PidsProjectorSavePayload(
        BlockPos blockPos,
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
        double scale) implements CustomPacketPayload {
    public static final Type<PidsProjectorSavePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "save_pids_projector"));
    public static final StreamCodec<RegistryFriendlyByteBuf, PidsProjectorSavePayload> STREAM_CODEC =
            StreamCodec.ofMember(PidsProjectorSavePayload::write, PidsProjectorSavePayload::read);

    public PidsProjectorSavePayload {
        customMessages = customMessages.clone();
        rowHidden = rowHidden.clone();
        platformIds = platformIds.clone();
    }

    @Override
    public Type<PidsProjectorSavePayload> type() {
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
        buffer.writeDouble(offsetX);
        buffer.writeDouble(offsetY);
        buffer.writeDouble(offsetZ);
        buffer.writeDouble(rotateX);
        buffer.writeDouble(rotateY);
        buffer.writeDouble(rotateZ);
        buffer.writeDouble(scale);
    }

    private static PidsProjectorSavePayload read(RegistryFriendlyByteBuf buffer) {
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
        return new PidsProjectorSavePayload(
                blockPos,
                customMessages,
                rowHidden,
                hidePlatformNumber,
                presetId,
                platformIds,
                buffer.readDouble(),
                buffer.readDouble(),
                buffer.readDouble(),
                buffer.readDouble(),
                buffer.readDouble(),
                buffer.readDouble(),
                buffer.readDouble());
    }
}
