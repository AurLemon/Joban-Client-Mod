package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record RequestStopsDataPayload(long vehicleId, long sidingId) implements CustomPacketPayload {
    public static final Type<RequestStopsDataPayload> TYPE = new Type<>(Constants.id("request_stops_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestStopsDataPayload> STREAM_CODEC =
            StreamCodec.composite(
                    ByteBufCodecs.VAR_LONG,
                    RequestStopsDataPayload::vehicleId,
                    ByteBufCodecs.VAR_LONG,
                    RequestStopsDataPayload::sidingId,
                    RequestStopsDataPayload::new);

    @Override
    public Type<RequestStopsDataPayload> type() {
        return TYPE;
    }
}
