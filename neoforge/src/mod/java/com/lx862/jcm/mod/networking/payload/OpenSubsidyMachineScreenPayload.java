package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenSubsidyMachineScreenPayload(BlockPos blockPos, int subsidyAmount, int cooldown) implements CustomPacketPayload {
    public static final Type<OpenSubsidyMachineScreenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "open_subsidy_machine_screen"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenSubsidyMachineScreenPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    OpenSubsidyMachineScreenPayload::blockPos,
                    ByteBufCodecs.VAR_INT,
                    OpenSubsidyMachineScreenPayload::subsidyAmount,
                    ByteBufCodecs.VAR_INT,
                    OpenSubsidyMachineScreenPayload::cooldown,
                    OpenSubsidyMachineScreenPayload::new);

    @Override
    public Type<OpenSubsidyMachineScreenPayload> type() {
        return TYPE;
    }
}
