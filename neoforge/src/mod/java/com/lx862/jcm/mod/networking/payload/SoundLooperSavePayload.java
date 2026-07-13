package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SoundLooperSavePayload(
        BlockPos blockPos,
        BlockPos corner1,
        BlockPos corner2,
        String soundId,
        int soundCategory,
        int repeatTick,
        float volume,
        boolean needRedstone,
        boolean limitRange) implements CustomPacketPayload {
    public static final Type<SoundLooperSavePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "save_sound_looper"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SoundLooperSavePayload> STREAM_CODEC =
            StreamCodec.ofMember(SoundLooperSavePayload::write, SoundLooperSavePayload::read);

    @Override
    public Type<SoundLooperSavePayload> type() {
        return TYPE;
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(blockPos);
        buffer.writeBlockPos(corner1);
        buffer.writeBlockPos(corner2);
        buffer.writeUtf(soundId);
        buffer.writeVarInt(soundCategory);
        buffer.writeVarInt(repeatTick);
        buffer.writeFloat(volume);
        buffer.writeBoolean(needRedstone);
        buffer.writeBoolean(limitRange);
    }

    private static SoundLooperSavePayload read(RegistryFriendlyByteBuf buffer) {
        return new SoundLooperSavePayload(
                buffer.readBlockPos(),
                buffer.readBlockPos(),
                buffer.readBlockPos(),
                buffer.readUtf(),
                buffer.readVarInt(),
                buffer.readVarInt(),
                buffer.readFloat(),
                buffer.readBoolean(),
                buffer.readBoolean());
    }
}
