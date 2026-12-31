package com.lx862.jcm.mod.networking.payload;

import io.netty.handler.codec.DecoderException;
import net.minecraft.network.RegistryFriendlyByteBuf;

final class PayloadCounts {
    private PayloadCounts() {}

    static int rows(RegistryFriendlyByteBuf buffer) {
        int rows = read(buffer);
        if (rows != 3 && rows != 4) throw new DecoderException("Invalid PIDS row count");
        return rows;
    }

    // Every encoded element consumes at least one byte, including empty UTF strings.
    static int read(RegistryFriendlyByteBuf buffer) {
        return read(buffer, Integer.MAX_VALUE);
    }

    static int read(RegistryFriendlyByteBuf buffer, int maximum) {
        int count = buffer.readVarInt();
        if (count < 0 || count > maximum || count > buffer.readableBytes()) throw new DecoderException("Invalid collection length");
        return count;
    }
}
