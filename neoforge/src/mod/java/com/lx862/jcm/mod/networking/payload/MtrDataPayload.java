package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.scripting.MTRDatasetHolder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record MtrDataPayload(String json) implements CustomPacketPayload {
    public static final Type<MtrDataPayload> TYPE = new Type<>(Constants.id("mtr_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MtrDataPayload> STREAM_CODEC =
            StreamCodec.composite(ByteBufCodecs.STRING_UTF8, MtrDataPayload::json, MtrDataPayload::new);

    public static MtrDataPayload from(MTRDatasetHolder data) {
        return new MtrDataPayload(data.serialize());
    }

    public MTRDatasetHolder toDatasetHolder() {
        return new MTRDatasetHolder(json);
    }

    @Override
    public Type<MtrDataPayload> type() {
        return TYPE;
    }
}
