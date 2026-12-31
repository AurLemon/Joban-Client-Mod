package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record RequestMtrDataPayload(long[] stationIds, long[] sidingIds, long[] routeIds, long[] platformIds) implements CustomPacketPayload {
    public static final Type<RequestMtrDataPayload> TYPE = new Type<>(Constants.id("request_mtr_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, RequestMtrDataPayload> STREAM_CODEC =
            StreamCodec.ofMember(RequestMtrDataPayload::write, RequestMtrDataPayload::read);

    public RequestMtrDataPayload {
        stationIds = stationIds.clone();
        sidingIds = sidingIds.clone();
        routeIds = routeIds.clone();
        platformIds = platformIds.clone();
    }

    @Override
    public Type<RequestMtrDataPayload> type() {
        return TYPE;
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        writeLongArray(buffer, stationIds);
        writeLongArray(buffer, sidingIds);
        writeLongArray(buffer, routeIds);
        writeLongArray(buffer, platformIds);
    }

    private static RequestMtrDataPayload read(RegistryFriendlyByteBuf buffer) {
        return new RequestMtrDataPayload(
                readLongArray(buffer),
                readLongArray(buffer),
                readLongArray(buffer),
                readLongArray(buffer));
    }

    private static void writeLongArray(RegistryFriendlyByteBuf buffer, long[] values) {
        buffer.writeVarInt(values.length);
        for (long value : values) {
            buffer.writeVarLong(value);
        }
    }

    private static long[] readLongArray(RegistryFriendlyByteBuf buffer) {
        long[] values = new long[PayloadCounts.read(buffer)];
        for (int i = 0; i < values.length; i++) {
            values[i] = buffer.readVarLong();
        }
        return values;
    }
}
