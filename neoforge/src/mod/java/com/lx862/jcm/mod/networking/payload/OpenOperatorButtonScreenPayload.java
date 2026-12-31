package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenOperatorButtonScreenPayload(BlockPos blockPos, boolean[] keyRequirements) implements CustomPacketPayload {
    public static final Type<OpenOperatorButtonScreenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "open_operator_button_screen"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenOperatorButtonScreenPayload> STREAM_CODEC =
            StreamCodec.composite(
                    BlockPos.STREAM_CODEC,
                    OpenOperatorButtonScreenPayload::blockPos,
                    ByteBufCodecs.BOOL.apply(ByteBufCodecs.list(4)),
                    payload -> toList(payload.keyRequirements()),
                    (blockPos, requirements) -> new OpenOperatorButtonScreenPayload(blockPos, toArray(requirements)));

    public OpenOperatorButtonScreenPayload {
        keyRequirements = keyRequirements.clone();
    }

    @Override
    public Type<OpenOperatorButtonScreenPayload> type() {
        return TYPE;
    }

    private static java.util.List<Boolean> toList(boolean[] requirements) {
        java.util.ArrayList<Boolean> list = new java.util.ArrayList<>(requirements.length);
        for (boolean requirement : requirements) {
            list.add(requirement);
        }
        return list;
    }

    private static boolean[] toArray(java.util.List<Boolean> requirements) {
        boolean[] values = new boolean[requirements.size()];
        for (int i = 0; i < requirements.size(); i++) {
            values[i] = requirements.get(i);
        }
        return values;
    }
}
