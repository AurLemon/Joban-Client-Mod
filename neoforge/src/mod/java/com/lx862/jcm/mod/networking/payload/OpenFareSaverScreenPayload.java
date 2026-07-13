package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenFareSaverScreenPayload(BlockPos blockPos, String prefix, int discount) implements CustomPacketPayload {
    public static final Type<OpenFareSaverScreenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "open_faresaver_screen"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenFareSaverScreenPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    OpenFareSaverScreenPayload::blockPos,
                    ByteBufCodecs.STRING_UTF8,
                    OpenFareSaverScreenPayload::prefix,
                    ByteBufCodecs.VAR_INT,
                    OpenFareSaverScreenPayload::discount,
                    OpenFareSaverScreenPayload::new);

    @Override
    public Type<OpenFareSaverScreenPayload> type() {
        return TYPE;
    }
}
