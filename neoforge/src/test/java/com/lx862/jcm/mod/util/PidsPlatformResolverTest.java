package com.lx862.jcm.mod.util;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

import com.lx862.jcm.mod.scripting.vehicle.VehicleMtrDataRegistry;
import org.junit.jupiter.api.Test;
import org.mtr.client.MinecraftClientData;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Position;
import org.mtr.core.data.TransportMode;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;

class PidsPlatformResolverTest {

    @Test
    void describesPlatformFromCacheWhenLiveMapMisses() {
        MinecraftClientData clientData = MinecraftClientData.getInstance();
        clientData.platformIdMap.clear();
        VehicleMtrDataRegistry.clear();

        Platform cachedPlatform = new Platform(
                new Position(0, 64, 0),
                new Position(1, 64, 0),
                TransportMode.TRAIN,
                clientData);
        cachedPlatform.setName("Platform 2");
        VehicleMtrDataRegistry.mtrData.addPlatform(cachedPlatform);
        VehicleMtrDataRegistry.mtrData.generateIdMapCache();

        assertSame(cachedPlatform, PidsPlatformResolver.resolvePlatform(cachedPlatform.getId()));
        assertEquals("Platform 2 (" + cachedPlatform.getId() + ")", PidsPlatformResolver.describePlatform(cachedPlatform.getId()));
        assertEquals("Platform 2", PidsPlatformResolver.getPlatformDisplayName(cachedPlatform.getId()));
    }

    @Test
    void prefersLivePlatformOverCachedCopy() {
        MinecraftClientData clientData = MinecraftClientData.getInstance();
        clientData.platformIdMap.clear();
        VehicleMtrDataRegistry.clear();

        Platform cachedPlatform = new Platform(
                new Position(0, 64, 0),
                new Position(1, 64, 0),
                TransportMode.TRAIN,
                clientData);
        cachedPlatform.setName("Cached");
        VehicleMtrDataRegistry.mtrData.addPlatform(cachedPlatform);
        VehicleMtrDataRegistry.mtrData.generateIdMapCache();

        Platform livePlatform = new Platform(
                new Position(0, 64, 0),
                new Position(1, 64, 0),
                TransportMode.TRAIN,
                clientData);
        livePlatform.setName("Live");
        clientData.platformIdMap.put(cachedPlatform.getId(), livePlatform);

        assertSame(livePlatform, PidsPlatformResolver.resolvePlatform(cachedPlatform.getId()));
        assertEquals("Live (" + cachedPlatform.getId() + ")", PidsPlatformResolver.describePlatform(cachedPlatform.getId()));
        assertEquals("Live", PidsPlatformResolver.getPlatformDisplayName(cachedPlatform.getId()));
    }

    @Test
    void preservesWhitespaceOnlyPlatformNamesLikeLegacyScreens() {
        MinecraftClientData clientData = MinecraftClientData.getInstance();
        clientData.platformIdMap.clear();
        VehicleMtrDataRegistry.clear();

        Platform platform = new Platform(
                new Position(0, 64, 0),
                new Position(1, 64, 0),
                TransportMode.TRAIN,
                clientData);
        platform.setName("   ");
        VehicleMtrDataRegistry.mtrData.addPlatform(platform);
        VehicleMtrDataRegistry.mtrData.generateIdMapCache();

        assertEquals("   ", PidsPlatformResolver.getPlatformDisplayName(platform.getId()));
        assertEquals("    (" + platform.getId() + ")", PidsPlatformResolver.describePlatform(platform.getId()));
    }

    @Test
    void fallsBackToPlatformIdWhenNoPlatformDataExists() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleMtrDataRegistry.clear();

        assertEquals("12345", PidsPlatformResolver.describePlatform(12345L));
        assertEquals("", PidsPlatformResolver.getPlatformDisplayName(12345L));
    }

    @Test
    void resolvesNearbyPlatformsInDistanceOrderWhenNoExplicitPlatformIdsAreConfigured() {
        MinecraftClientData clientData = MinecraftClientData.getInstance();
        clientData.platformIdMap.clear();
        clientData.platformIdToPosition.clear();
        VehicleMtrDataRegistry.clear();

        Platform nearest = new Platform(
                new Position(0, 64, 0),
                new Position(1, 64, 0),
                TransportMode.TRAIN,
                clientData);
        Platform second = new Platform(
                new Position(3, 64, 0),
                new Position(4, 64, 0),
                TransportMode.TRAIN,
                clientData);
        Platform outOfRange = new Platform(
                new Position(20, 64, 0),
                new Position(21, 64, 0),
                TransportMode.TRAIN,
                clientData);

        clientData.platformIdToPosition.put(nearest.getId(), new Position(0, 64, 0));
        clientData.platformIdToPosition.put(second.getId(), new Position(3, 64, 0));
        clientData.platformIdToPosition.put(outOfRange.getId(), new Position(20, 64, 0));

        LongArrayList resolved = PidsPlatformResolver.resolvePlatformIdsFromPosition(
                new Position(0, 68, 0),
                new org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet());

        assertEquals(2, resolved.size());
        assertEquals(nearest.getId(), resolved.getLong(0));
        assertEquals(second.getId(), resolved.getLong(1));
    }
}
