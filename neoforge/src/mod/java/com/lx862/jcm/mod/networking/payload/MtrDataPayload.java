package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.scripting.MTRDatasetHolder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record MtrDataPayload(String json) implements CustomPacketPayload {
    private static final int MAX_JSON = 262144;
    public static final Type<MtrDataPayload> TYPE = new Type<>(Constants.id("mtr_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, MtrDataPayload> STREAM_CODEC =
            StreamCodec.ofMember((payload, buffer) -> buffer.writeUtf(payload.json, MAX_JSON), buffer -> {
                int start = buffer.readerIndex();
                String json = buffer.readUtf(MAX_JSON);
                com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache.mtrDataByteCounter += buffer.readerIndex() - start;
                return new MtrDataPayload(json);
            });

    // Both consumers merge by ID. Split only between complete records, never within UTF or JSON.
    public static java.util.List<MtrDataPayload> batches(MTRDatasetHolder data) {
        String json = data.serialize();
        if (json.length() <= MAX_JSON) return java.util.List.of(new MtrDataPayload(json));
        var result = new java.util.ArrayList<MtrDataPayload>();
        var root = com.google.gson.JsonParser.parseString(json).getAsJsonObject();
        for (var field : root.entrySet()) {
            String prefix = "{\"" + field.getKey() + "\":[";
            var current = new StringBuilder(prefix);
            for (var entry : field.getValue().getAsJsonArray()) {
                String record = entry.toString();
                if (prefix.length() + record.length() + 2 > MAX_JSON) {
                    org.slf4j.LoggerFactory.getLogger(MtrDataPayload.class).warn("Oversized MTR record in {}", field.getKey());
                    continue;
                }
                if (current.length() + record.length() + 3 > MAX_JSON && current.length() > prefix.length()) {
                    result.add(new MtrDataPayload(current.append("]}").toString()));
                    current = new StringBuilder(prefix);
                }
                if (current.length() > prefix.length()) current.append(',');
                current.append(record);
            }
            if (current.length() > prefix.length()) result.add(new MtrDataPayload(current.append("]}").toString()));
        }
        return result;
    }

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
