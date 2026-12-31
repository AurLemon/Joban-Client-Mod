package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.block.entity.PIDSProjectorBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;

public record OpenPidsProjectorScreenPayload(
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
        double scale) implements CustomPacketPayload {
    public static final Type<OpenPidsProjectorScreenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "open_pids_projector_screen"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenPidsProjectorScreenPayload> STREAM_CODEC =
            StreamCodec.ofMember(OpenPidsProjectorScreenPayload::write, OpenPidsProjectorScreenPayload::read);

    public OpenPidsProjectorScreenPayload {
        customMessages = customMessages.clone();
        rowHidden = rowHidden.clone();
        platformIds = platformIds.clone();
    }

    public static OpenPidsProjectorScreenPayload fromBlockEntity(BlockPos blockPos, PIDSProjectorBlockEntity blockEntity) {
        return new OpenPidsProjectorScreenPayload(
                blockPos,
                blockEntity.getPIDSType(),
                blockEntity.getCustomMessages(),
                blockEntity.getRowHidden(),
                blockEntity.platformNumberHidden(),
                blockEntity.getPresetId(),
                new LongArrayList(blockEntity.getPlatformIds()).toLongArray(),
                blockEntity.getOffsetX(),
                blockEntity.getOffsetY(),
                blockEntity.getOffsetZ(),
                blockEntity.getRotateX(),
                blockEntity.getRotateY(),
                blockEntity.getRotateZ(),
                blockEntity.getScale());
    }

    @Override
    public Type<OpenPidsProjectorScreenPayload> type() {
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
        buffer.writeDouble(offsetX);
        buffer.writeDouble(offsetY);
        buffer.writeDouble(offsetZ);
        buffer.writeDouble(rotateX);
        buffer.writeDouble(rotateY);
        buffer.writeDouble(rotateZ);
        buffer.writeDouble(scale);
    }

    private static OpenPidsProjectorScreenPayload read(RegistryFriendlyByteBuf buffer) {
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
        return new OpenPidsProjectorScreenPayload(
                blockPos,
                pidsType,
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
