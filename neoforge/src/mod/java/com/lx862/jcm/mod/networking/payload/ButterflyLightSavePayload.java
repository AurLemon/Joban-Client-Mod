package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ButterflyLightSavePayload(BlockPos blockPos, int secondsToBlink) implements CustomPacketPayload {
    public static final Type<ButterflyLightSavePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "save_butterfly_light"));
    public static final StreamCodec<RegistryFriendlyByteBuf, ButterflyLightSavePayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    ButterflyLightSavePayload::blockPos,
                    ByteBufCodecs.VAR_INT,
                    ButterflyLightSavePayload::secondsToBlink,
                    ButterflyLightSavePayload::new);

    @Override
    public Type<ButterflyLightSavePayload> type() {
        return TYPE;
    }
}
