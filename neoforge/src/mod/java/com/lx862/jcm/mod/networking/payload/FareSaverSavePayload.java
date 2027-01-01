package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record FareSaverSavePayload(BlockPos blockPos, String prefix, int discount) implements CustomPacketPayload {
    public static final int MAX_DISCOUNT = 1_000_000;
    public static final Type<FareSaverSavePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "save_faresaver"));
    public static final StreamCodec<RegistryFriendlyByteBuf, FareSaverSavePayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    FareSaverSavePayload::blockPos,
                    ByteBufCodecs.STRING_UTF8,
                    FareSaverSavePayload::prefix,
                    ByteBufCodecs.VAR_INT,
                    FareSaverSavePayload::discount,
                    FareSaverSavePayload::new);

    @Override
    public Type<FareSaverSavePayload> type() {
        return TYPE;
    }
}
