package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenButterflyLightScreenPayload(BlockPos blockPos, int secondsToBlink) implements CustomPacketPayload {
    public static final Type<OpenButterflyLightScreenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "open_butterfly_light_screen"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenButterflyLightScreenPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    OpenButterflyLightScreenPayload::blockPos,
                    ByteBufCodecs.VAR_INT,
                    OpenButterflyLightScreenPayload::secondsToBlink,
                    OpenButterflyLightScreenPayload::new);

    @Override
    public Type<OpenButterflyLightScreenPayload> type() {
        return TYPE;
    }
}
