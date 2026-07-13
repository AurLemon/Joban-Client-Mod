package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SubsidyMachineSavePayload(BlockPos blockPos, int subsidyAmount, int cooldown) implements CustomPacketPayload {
    public static final Type<SubsidyMachineSavePayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "save_subsidy_machine"));
    public static final StreamCodec<RegistryFriendlyByteBuf, SubsidyMachineSavePayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    SubsidyMachineSavePayload::blockPos,
                    ByteBufCodecs.VAR_INT,
                    SubsidyMachineSavePayload::subsidyAmount,
                    ByteBufCodecs.VAR_INT,
                    SubsidyMachineSavePayload::cooldown,
                    SubsidyMachineSavePayload::new);

    @Override
    public Type<SubsidyMachineSavePayload> type() {
        return TYPE;
    }
}
