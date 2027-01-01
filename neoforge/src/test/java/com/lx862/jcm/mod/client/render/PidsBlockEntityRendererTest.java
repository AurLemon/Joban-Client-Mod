package com.lx862.jcm.mod.client.render;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import com.lx862.jcm.mod.scripting.vehicle.PidsRuntimeTextResolver;
import com.lx862.jcm.mod.scripting.vehicle.VehicleMtrDataRegistry;
import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mtr.client.MinecraftClientData;
import org.mtr.core.data.Data;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Position;
import org.mtr.core.data.Route;
import org.mtr.core.data.TransportMode;
import org.mtr.core.operation.ArrivalResponse;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;

class PidsBlockEntityRendererTest {

    @Test
    void decoratesNonPids1aCustomMessagesWithCircularPrefix() {
        assertEquals(
                "Clockwise via SERVICE NOTICE",
                PidsCustomMessageFormatter.decorate(
                        "SERVICE NOTICE",
                        createArrival(Route.CircularState.CLOCKWISE),
                        false));
        assertEquals(
                "Anticlockwise via SERVICE NOTICE",
                PidsCustomMessageFormatter.decorate(
                        "SERVICE NOTICE",
                        createArrival(Route.CircularState.ANTICLOCKWISE),
                        false));
    }

    @Test
    void leavesPids1aCustomMessagesUndecorated() {
        assertEquals(
                "SERVICE NOTICE",
                PidsCustomMessageFormatter.decorate(
                        "SERVICE NOTICE",
                        createArrival(Route.CircularState.CLOCKWISE),
                        true));
    }

    @Test
    void leavesArrivalDestinationRowsUndecoratedWhenNoCircularArrivalExists() {
        assertEquals(
                "Airport",
                PidsCustomMessageFormatter.decorate(
                        "Airport",
                        null,
                        false));
    }

    @Test
    void standardDestinationOptionsDoNotFallbackToRouteNameWhenRouteNumberIsBlank() {
        assertArrayEquals(
                new String[] {"Airport", "Expo"},
                PidsDestinationOptions.getStandardDestinationOptions(
                        "",
                        "Airport|Expo",
                        true,
                        false));
    }

    @Test
    void standardDestinationOptionsKeepEmptyDestinationBlank() {
        assertArrayEquals(
                new String[] {"AEL", "EAL"},
                PidsDestinationOptions.getStandardDestinationOptions(
                        "AEL|EAL",
                        "",
                        true,
                        false));
    }

    @Test
    void standardDestinationOptionsPreserveLegacyWhitespaceForEmptyEmbeddedRouteSegments() {
        assertArrayEquals(
                new String[] {"AEL Airport", " Expo"},
                PidsDestinationOptions.getStandardDestinationOptions(
                        "AEL|",
                        "Airport|Expo",
                        true,
                        false));
    }

    @Test
    void circularDestinationUsesCjkPrefixForFullWidthPunctuationLikeLegacyRenderer() {
        assertEquals(
                "順時針經「Airport」",
                PidsDestinationFormatter.decorate(
                        Route.CircularState.CLOCKWISE,
                        false,
                        "「Airport」"));
    }

    @Test
    void preservesWhitespaceOnlyCustomMessagesLikeLegacyPresetLogic() {
        assertEquals(" ", PidsCustomMessageSupport.normalize(" "));
        assertEquals("", PidsCustomMessageSupport.normalize(null));
    }

    @Test
    void emptyCustomMessageDoesNotCreatePhantomBlankCycleButNonEmptyMessageKeepsEmptySegments() {
        assertArrayEquals(new String[0], PidsCustomMessageSupport.splitForDisplay(""));
        assertArrayEquals(new String[] {"", ""}, PidsCustomMessageSupport.splitForDisplay("|"));
        assertArrayEquals(new String[] {"A", ""}, PidsCustomMessageSupport.splitForDisplay("A|"));
    }

    @Test
    void platformBadgeSplitsTranslationsWithoutChangingSingleNames() {
        assertArrayEquals(new String[] {"Platform 12"}, PidsRenderSupport.splitCycleValues("Platform 12"));
        assertArrayEquals(new String[] {"12A-East"}, PidsRenderSupport.splitCycleValues("12A-East"));
        assertArrayEquals(new String[] {"   "}, PidsRenderSupport.splitCycleValues("   "));
        assertArrayEquals(new String[] {""}, PidsRenderSupport.splitCycleValues(""));
        assertArrayEquals(new String[] {"HT", "01"}, PidsRenderSupport.splitCycleValues("HT|01"));
    }

    @Test
    void routeBadgePreservesWhitespaceOnlyRouteNumbersLikeLegacyPresetRenderer() {
        assertEquals("   ", PidsRouteBadgeFormatter.format("   "));
    }

    @Test
    void routeBadgeDoesNotInventRouteNameWhenRouteNumberIsEmpty() {
        assertEquals("", PidsRouteBadgeFormatter.format(""));
        assertEquals("?", PidsRouteBadgeFormatter.format(null));
    }

    @Test
    void fallbackPreservesWhitespaceOnlyPlatformLabelsLikeLegacyResolvers() {
        assertEquals("   ", PidsRenderSupport.fallback("   ", "?"));
        assertEquals("?", PidsRenderSupport.fallback(null, "?"));
    }

    @Test
    void resolvesRuntimeAwareCustomMessageUsingMatchedVehiclePlatform() {
        MinecraftClientData clientData = MinecraftClientData.getInstance();
        clientData.platformIdMap.clear();
        clientData.platformIdToPosition.clear();
        VehicleMtrDataRegistry.clear();

        Platform platform = new Platform(
                new Position(0, 64, 0),
                new Position(1, 64, 0),
                TransportMode.TRAIN,
                clientData);
        platform.setName("Platform 2");
        VehicleMtrDataRegistry.mtrData.addPlatform(platform);
        VehicleMtrDataRegistry.mtrData.generateIdMapCache();

        LongAVLTreeSet configuredPlatforms = new LongAVLTreeSet(new long[] {platform.getId()});
        VehicleRuntimeBridge.VehicleRuntimeState unrelatedVehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                1L,
                10L,
                999L,
                888L,
                0D,
                false,
                false,
                0D,
                0D,
                0D,
                0,
                4,
                0D,
                true,
                false,
                1,
                1,
                true,
                List.of(new VehicleRuntimeBridge.VehicleRuntimeStop(999L, 1L, 888L, "Elsewhere", "Depot", "", 100D, false, false)));
        VehicleRuntimeBridge.VehicleRuntimeState matchingVehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                9999L,
                0D,
                false,
                false,
                1D,
                1D,
                20D,
                2,
                8,
                16.25D,
                true,
                false,
                2,
                2,
                true,
                List.of(
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, platform.getId(), "Central", "Airport", "Express", 1200D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 555555L, "Harbor", "Depot", "", 1800D, false, false)));

        String resolved = PidsRuntimeTextResolver.resolve(
                "{vehicle_station}|{vehicle_next_platform}|{vehicle_route_id}",
                new Position(0, 64, 0),
                configuredPlatforms,
                0L,
                false,
                false,
                3,
                List.of(unrelatedVehicle, matchingVehicle));

        assertEquals("Central|Platform 2|12", resolved);
    }

    @Test
    void resolvesRuntimeAwareCustomMessageUsingNearbyPlatformWhenNoExplicitPlatformsAreConfigured() {
        MinecraftClientData clientData = MinecraftClientData.getInstance();
        clientData.platformIdMap.clear();
        clientData.platformIdToPosition.clear();
        VehicleMtrDataRegistry.clear();

        Platform platform = new Platform(
                new Position(0, 64, 0),
                new Position(1, 64, 0),
                TransportMode.TRAIN,
                clientData);
        platform.setName("Platform 7");
        VehicleMtrDataRegistry.mtrData.addPlatform(platform);
        VehicleMtrDataRegistry.mtrData.generateIdMapCache();
        clientData.platformIdToPosition.put(platform.getId(), new Position(0, 64, 0));

        VehicleRuntimeBridge.VehicleRuntimeState matchingVehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                55L,
                77L,
                88L,
                9999L,
                0D,
                false,
                false,
                1D,
                1D,
                20D,
                2,
                8,
                16.25D,
                true,
                false,
                2,
                2,
                true,
                List.of(new VehicleRuntimeBridge.VehicleRuntimeStop(88L, 200L, platform.getId(), "Harbor", "Expo", "Limited", 1200D, false, false)));

        String resolved = PidsRuntimeTextResolver.resolve(
                "{vehicle_station}|{vehicle_next_platform}|{vehicle_route_id}",
                new Position(0, 68, 0),
                new LongAVLTreeSet(),
                0L,
                false,
                false,
                1,
                List.of(matchingVehicle));

        assertEquals("Harbor|Platform 7|88", resolved);
    }

    private static ArrivalResponse createArrival(Route.CircularState circularState) {
        Data data = new Data() {
        };
        Route route = new Route(TransportMode.TRAIN, data);
        route.setCircularState(circularState);
        route.setRouteNumber("AEL");
        Platform platform = new Platform(new Position(0, 0, 0), new Position(0, 0, 1), TransportMode.TRAIN, data);
        return new ArrivalResponse("Airport", 0L, 0L, 0L, true, 0L, 0, route, platform);
    }
}
