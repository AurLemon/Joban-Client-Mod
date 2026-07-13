package com.lx862.jcm.mod.scripting.vehicle;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.lx862.jcm.mod.networking.payload.MissingMtrDataRequestPlanner;
import org.junit.jupiter.api.Test;
import org.mtr.client.MinecraftClientData;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Position;
import org.mtr.core.data.Siding;
import org.mtr.core.data.Station;
import org.mtr.core.data.TransportMode;

class VehicleDataCacheLookupTest {

    @Test
    void resolvesStationPlatformAndSidingFromCacheWhenLiveMapsMiss() {
        MinecraftClientData clientData = MinecraftClientData.getInstance();
        clientData.stationIdMap.clear();
        clientData.platformIdMap.clear();
        clientData.sidingIdMap.clear();
        VehicleMtrDataRegistry.clear();

        Station station = new Station(clientData);
        station.setName("Central");
        VehicleMtrDataRegistry.mtrData.addStation(station);

        Platform platform = new Platform(
                new Position(0, 64, 0),
                new Position(1, 64, 0),
                TransportMode.TRAIN,
                clientData);
        platform.setName("Platform 2");
        VehicleMtrDataRegistry.mtrData.addPlatform(platform);

        Siding siding = new Siding(
                new Position(0, 64, 0),
                new Position(10, 64, 0),
                10D,
                TransportMode.TRAIN,
                clientData);
        VehicleMtrDataRegistry.mtrData.addSiding(siding);
        VehicleMtrDataRegistry.mtrData.generateIdMapCache();

        assertSame(station, VehicleMtrDataRegistry.resolveStation(clientData, station.getId()));
        assertSame(platform, VehicleMtrDataRegistry.resolvePlatform(clientData, platform.getId()));
        assertSame(siding, VehicleMtrDataRegistry.resolveSiding(clientData, siding.getId()));
    }

    @Test
    void prefersLiveEntriesOverCachedCopies() {
        MinecraftClientData clientData = MinecraftClientData.getInstance();
        clientData.stationIdMap.clear();
        VehicleMtrDataRegistry.clear();

        Station cachedStation = new Station(clientData);
        cachedStation.setName("Cached");
        VehicleMtrDataRegistry.mtrData.addStation(cachedStation);

        Station liveStation = new Station(clientData);
        liveStation.setName("Live");
        clientData.stationIdMap.put(cachedStation.getId(), liveStation);

        assertSame(liveStation, VehicleMtrDataRegistry.resolveStation(clientData, cachedStation.getId()));
        assertEquals("Live", VehicleMtrDataRegistry.resolveStation(clientData, cachedStation.getId()).getName());
    }

    @Test
    void filtersMissingRequestsWhenLiveClientDataAlreadyHasEntries() {
        MinecraftClientData clientData = MinecraftClientData.getInstance();
        clientData.stationIdMap.clear();
        clientData.platformIdMap.clear();
        clientData.sidingIdMap.clear();
        clientData.simplifiedRouteIdMap.clear();
        VehicleMtrDataRegistry.clear();

        Station liveStation = new Station(clientData);
        clientData.stationIdMap.put(liveStation.getId(), liveStation);

        Platform livePlatform = new Platform(
                new Position(0, 64, 0),
                new Position(1, 64, 0),
                TransportMode.TRAIN,
                clientData);
        clientData.platformIdMap.put(livePlatform.getId(), livePlatform);

        Siding liveSiding = new Siding(
                new Position(0, 64, 0),
                new Position(10, 64, 0),
                10D,
                TransportMode.TRAIN,
                clientData);
        clientData.sidingIdMap.put(liveSiding.getId(), liveSiding);

        MissingMtrDataRequestPlanner.MissingIds filtered = MissingMtrDataRequestPlanner.filterResolvedByLiveData(
                new MissingMtrDataRequestPlanner.MissingIds(
                        new long[]{liveStation.getId(), 901L},
                        new long[]{liveSiding.getId(), 902L},
                        new long[]{903L},
                        new long[]{livePlatform.getId(), 904L}),
                clientData);

        assertArrayEquals(new long[]{901L}, filtered.stationIds());
        assertArrayEquals(new long[]{902L}, filtered.sidingIds());
        assertArrayEquals(new long[]{903L}, filtered.routeIds());
        assertArrayEquals(new long[]{904L}, filtered.platformIds());
    }
}
