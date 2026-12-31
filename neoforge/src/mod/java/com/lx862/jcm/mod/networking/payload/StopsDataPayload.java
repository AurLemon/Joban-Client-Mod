package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;

public record StopsDataPayload(long vehicleId, long sidingId, List<RouteStopsPayload> routes) implements CustomPacketPayload {
    public static final Type<StopsDataPayload> TYPE = new Type<>(Constants.id("stops_data"));
    public static final StreamCodec<RegistryFriendlyByteBuf, StopsDataPayload> STREAM_CODEC =
            StreamCodec.ofMember(StopsDataPayload::write, StopsDataPayload::read);

    public StopsDataPayload {
        routes = List.copyOf(routes);
    }

    public static StopsDataPayload from(long vehicleId, long sidingId, SimplifiedStopsData data) {
        return new StopsDataPayload(vehicleId, sidingId, StopsDataMapper.toRoutePayloads(data));
    }

    public SimplifiedStopsData toSimplifiedStopsData() {
        return StopsDataMapper.toSimplifiedStopsData(routes);
    }

    @Override
    public Type<StopsDataPayload> type() {
        return TYPE;
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeVarLong(vehicleId);
        buffer.writeVarLong(sidingId);
        buffer.writeVarInt(routes.size());
        for (RouteStopsPayload route : routes) {
            buffer.writeVarLong(route.routeId());
            buffer.writeVarInt(route.stops().size());
            for (StopPayload stop : route.stops()) {
                buffer.writeVarLong(stop.stationId());
                buffer.writeVarLong(stop.platformId());
                buffer.writeDouble(stop.distance());
                buffer.writeUtf(stop.destination());
                buffer.writeUtf(stop.customDestination());
                buffer.writeBoolean(stop.turnbackPlatform());
                buffer.writeBoolean(stop.routeSwitchover());
            }
        }
    }

    private static StopsDataPayload read(RegistryFriendlyByteBuf buffer) {
        int start = buffer.readerIndex();
        long vehicleId = buffer.readVarLong();
        long sidingId = buffer.readVarLong();
        int routeCount = PayloadCounts.read(buffer);
        List<RouteStopsPayload> routes = new ArrayList<>(routeCount);
        for (int i = 0; i < routeCount; i++) {
            long routeId = buffer.readVarLong();
            int stopCount = PayloadCounts.read(buffer);
            List<StopPayload> stops = new ArrayList<>(stopCount);
            for (int j = 0; j < stopCount; j++) {
                stops.add(new StopPayload(
                        buffer.readVarLong(),
                        buffer.readVarLong(),
                        buffer.readDouble(),
                        buffer.readUtf(),
                        buffer.readUtf(),
                        buffer.readBoolean(),
                        buffer.readBoolean()));
            }
            routes.add(new RouteStopsPayload(routeId, stops));
        }
        com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache.stopsDataByteCounter += buffer.readerIndex() - start;
        return new StopsDataPayload(vehicleId, sidingId, routes);
    }

    public record RouteStopsPayload(long routeId, List<StopPayload> stops) {
        public RouteStopsPayload {
            stops = List.copyOf(stops);
        }
    }

    public record StopPayload(
            long stationId,
            long platformId,
            double distance,
            String destination,
            String customDestination,
            boolean turnbackPlatform,
            boolean routeSwitchover) {
    }
}
