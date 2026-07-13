package com.lx862.jcm.mod.util;

import com.lx862.jcm.mod.shared.mtr.RouteInterchangeData;
import com.lx862.jcm.mod.scripting.vehicle.VehicleMtrDataRegistry;
import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import java.util.Map;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.mtr.client.MinecraftClientData;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Position;
import org.mtr.core.data.TransportMode;

import static org.junit.jupiter.api.Assertions.assertEquals;

class PidsDynamicTextResolverTest {

    @Test
    void resolvesVehicleAndWorldPlaceholders() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                34L,
                0D,
                true,
                true,
                1.25D,
                2.5D,
                20D,
                4,
                8,
                16.25D,
                false,
                -1,
                true,
                false,
                2,
                3,
                true,
                List.of(
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Central", "Airport", "Express", 1200D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 346L, "Harbor", "Depot", "", 1800D, false, false)),
                123L,
                0.75D,
                true,
                40L,
                12L,
                false,
                -1,
                0D,
                0D,
                "joban_train_a",
                22.5D,
                3.2D,
                "TRAIN",
                true,
                false,
                150D,
                105D);

        String resolved = PidsDynamicTextResolver.resolve(
                "{time}|{day}|{weather}|{time_period}|{weatherChin}|{worldPlayer}|{vehicle_route_id}|{vehicle_siding_id}|{vehicle_platform_id}|{vehicle_stop_count}|{vehicle_route_count}|{vehicle_car_count}|{vehicle_speed}|{vehicle_speed_kmh}|{vehicle_manual}|{vehicle_manual_allowed}|{vehicle_manual_to_automatic_time}|{vehicle_on_route}|{vehicle_reversed}|{vehicle_terminating}|{vehicle_power_level}|{vehicle_notch_position}|{vehicle_acceleration}|{vehicle_deceleration}|{vehicle_max_manual_speed}|{vehicle_departure_index}|{vehicle_door_value}|{vehicle_door_opening}|{vehicle_total_dwell_time}|{vehicle_elapsed_dwell_time}|{vehicle_client_player_riding}|{vehicle_rail_index}|{vehicle_rail_speed_limit_kmh}|{vehicle_rail_speed_limit_per_tick}|{vehicle_primary_car_id}|{vehicle_first_car_length}|{vehicle_first_car_width}|{vehicle_transport_mode}|{vehicle_left_door_open}|{vehicle_right_door_open}|{vehicle_first_car_rail_progress}|{vehicle_last_car_rail_progress}|{vehicle_destination}|{vehicle_destination_station}|{vehicle_station}|{vehicle_next_platform}|{vehicle_turnback_platform}|{vehicle_reverse_at_platform}|{vehicle_route_interchange_count}|{vehicle_connecting_interchange_count}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("08:30|4|Sunny|Morning|晴天|6|12|77|345|3|2|8|16.3|58.5|true|false|-1|true|false|true|4|0.80|1.25|2.50|20.0|123|0.75|true|40|12|false|-1|0.0|0.000|joban_train_a|22.50|3.20|TRAIN|true|false|150.00|105.00|Express||Central|345|false|false|0|0", resolved);
    }

    @Test
    void fallsBackWhenVehicleStateMissing() {
        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_route_id}|{vehicle_siding_id}|{vehicle_platform_id}|{vehicle_stop_count}|{vehicle_route_count}|{vehicle_car_count}|{vehicle_speed}|{vehicle_speed_kmh}|{vehicle_manual}|{vehicle_manual_allowed}|{vehicle_manual_to_automatic_time}|{vehicle_on_route}|{vehicle_reversed}|{vehicle_terminating}|{vehicle_power_level}|{vehicle_notch_position}|{vehicle_acceleration}|{vehicle_deceleration}|{vehicle_max_manual_speed}|{vehicle_departure_index}|{vehicle_door_value}|{vehicle_door_opening}|{vehicle_total_dwell_time}|{vehicle_elapsed_dwell_time}|{vehicle_client_player_riding}|{vehicle_rail_index}|{vehicle_rail_speed_limit_kmh}|{vehicle_rail_speed_limit_per_tick}|{vehicle_primary_car_id}|{vehicle_first_car_length}|{vehicle_first_car_width}|{vehicle_transport_mode}|{vehicle_left_door_open}|{vehicle_right_door_open}|{vehicle_first_car_rail_progress}|{vehicle_last_car_rail_progress}|{vehicle_destination}|{vehicle_destination_station}|{vehicle_station}|{vehicle_next_platform}|{vehicle_turnback_platform}|{vehicle_reverse_at_platform}|{vehicle_route_interchange_count}|{vehicle_connecting_interchange_count}",
                "00:00",
                0,
                "Sunny",
                "Morning",
                "晴天",
                0,
                null);

        assertEquals("|||0|0|0|0.0|0.0|false|false|-1|false|false|false|0|0.00|0.0|0.0|0.0|0|0.0|false|-1|0|false|-1|0.0|0.000||0.0|0.0||false|false|0.0|0.0|||||false|false|0|0", resolved);
    }

    @Test
    void resolvesManualRuntimePlaceholders() {
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                34L,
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
                45,
                true,
                false,
                2,
                0,
                true,
                List.of());

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_manual_allowed}|{vehicle_manual_to_automatic_time}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("true|45", resolved);
    }

    @Test
    void resolvesExtendedStopSemanticsPlaceholders() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                345L,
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
                        new VehicleRuntimeBridge.VehicleRuntimeStop(
                                12L,
                                200L,
                                345L,
                                "Central",
                                "Airport",
                                "Express",
                                "Terminal",
                                1200D,
                                true,
                                false,
                                true,
                                13L,
                                346L,
                                "Harbor",
                                List.of(new RouteInterchangeData(0x123456, "Blue Line"), new RouteInterchangeData(0x654321, "Green Line")),
                                Map.of("Transfer", List.of(new RouteInterchangeData(0xABCDEF, "Airport Express"))))));

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_destination_station}|{vehicle_turnback_platform}|{vehicle_reverse_at_platform}|{vehicle_round_up_route_id}|{vehicle_round_up_platform_id}|{vehicle_round_up_station}|{vehicle_route_interchange_count}|{vehicle_connecting_interchange_count}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("Terminal|true|true|13|346|Harbor|2|1", resolved);
    }

    @Test
    void prefersNonSwitchoverStopForDisplayPlaceholders() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                34L,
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
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Switchover", "Turnback", "", 100D, false, true),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 346L, "Central", "Airport", "Express", 1200D, false, false)));

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_destination}|{vehicle_station}|{vehicle_next_platform}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("Express|Central|346", resolved);
    }

    @Test
    void prefersCurrentPlatformMatchedStopForDisplayPlaceholders() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                346L,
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
                false,
                List.of(
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Central", "Airport", "Express", -1D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 346L, "Harbor", "Depot", "", -1D, false, false)));

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_destination}|{vehicle_station}|{vehicle_next_platform}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("Depot|Harbor|346", resolved);
    }

    @Test
    void prefersNextStopByRailProgressWhenDistancesAvailable() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                345L,
                150D,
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
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Central", "Airport", "Express", 100D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 346L, "Harbor", "Depot", "", 200D, false, false)));

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_destination}|{vehicle_station}|{vehicle_next_platform}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("Depot|Harbor|346", resolved);
    }

    @Test
    void skipsForwardPastSwitchoverStopInsteadOfFallingBackToEarlierStop() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                345L,
                150D,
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
                3,
                3,
                true,
                List.of(
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Central", "Airport", "Express", 100D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(13L, 201L, 346L, "Switchover", "Turnback", "", 200D, false, true),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(13L, 202L, 347L, "Harbor", "Depot", "", 300D, false, false)));

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_destination}|{vehicle_station}|{vehicle_next_platform}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("Depot|Harbor|347", resolved);
    }

    @Test
    void usesLastStopInsteadOfFirstWhenRailProgressPassedEntireRoute() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                0L,
                350D,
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
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Central", "Airport", "Express", 100D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 346L, "Harbor", "Depot", "", 200D, false, false)));

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_destination}|{vehicle_station}|{vehicle_next_platform}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("Depot|Harbor|346", resolved);
    }

    @Test
    void usesDisplayPlatformIdWhenCurrentPlatformAlreadyPassed() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                345L,
                150D,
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
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Central", "Airport", "Express", 100D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 346L, "Harbor", "Depot", "", 200D, false, false)));

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_platform_id}|{vehicle_next_platform}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("346|346", resolved);
    }

    @Test
    void preservesCurrentPlatformIdWhenStillCurrent() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                345L,
                50D,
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
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Central", "Airport", "Express", 100D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 346L, "Harbor", "Depot", "", 200D, false, false)));

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_platform_id}|{vehicle_next_platform}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("345|345", resolved);
    }

    @Test
    void limitedFallbackWithoutCurrentPlatformEvidenceKeepsVehiclePlaceholdersBlank() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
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
                3,
                3,
                false,
                List.of(
                        new VehicleRuntimeBridge.VehicleRuntimeStop(11L, 200L, 345L, "Central", "Airport", "Express", -1D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(22L, 201L, 346L, "Harbor", "Depot", "", -1D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(33L, 202L, 347L, "Terminal", "Yard", "", -1D, false, false)));

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_destination}|{vehicle_station}|{vehicle_next_platform}|{vehicle_platform_id}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("|||", resolved);
    }

    @Test
    void staleCurrentPlatformDoesNotOverrideLastStopAfterRouteFinished() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                345L,
                350D,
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
                3,
                3,
                true,
                List.of(
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 200L, 345L, "Central", "Airport", "Express", 100D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 201L, 346L, "Harbor", "Depot", "", 200D, false, false),
                        new VehicleRuntimeBridge.VehicleRuntimeStop(12L, 202L, 347L, "Terminal", "Depot", "", 300D, false, false)));

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_destination}|{vehicle_station}|{vehicle_next_platform}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("Depot|Terminal|347", resolved);
    }

    @Test
    void usesCachedPlatformNameWhenLivePlatformMapIsStillMissingEntry() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleMtrDataRegistry.clear();

        Platform cachedPlatform = new Platform(
                new Position(0, 64, 0),
                new Position(1, 64, 0),
                TransportMode.TRAIN,
                MinecraftClientData.getInstance());
        cachedPlatform.setName("Platform 2");
        VehicleMtrDataRegistry.mtrData.addPlatform(cachedPlatform);
        VehicleMtrDataRegistry.mtrData.generateIdMapCache();

        long platformId = cachedPlatform.getId();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                platformId,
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
                1,
                1,
                true,
                List.of(new VehicleRuntimeBridge.VehicleRuntimeStop(
                        12L,
                        200L,
                        platformId,
                        "Central",
                        "Airport",
                        "Express",
                        100D,
                        false,
                        false)));

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_next_platform}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("Platform 2", resolved);
    }

    @Test
    void preservesWhitespaceOnlyVehicleDisplayFieldsLikeLegacyWrappers() {
        MinecraftClientData.getInstance().platformIdMap.clear();
        VehicleMtrDataRegistry.clear();

        Platform cachedPlatform = new Platform(
                new Position(0, 64, 0),
                new Position(1, 64, 0),
                TransportMode.TRAIN,
                MinecraftClientData.getInstance());
        cachedPlatform.setName("   ");
        VehicleMtrDataRegistry.mtrData.addPlatform(cachedPlatform);
        VehicleMtrDataRegistry.mtrData.generateIdMapCache();

        long platformId = cachedPlatform.getId();
        VehicleRuntimeBridge.VehicleRuntimeState vehicle = new VehicleRuntimeBridge.VehicleRuntimeState(
                99L,
                77L,
                12L,
                platformId,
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
                1,
                1,
                true,
                List.of(new VehicleRuntimeBridge.VehicleRuntimeStop(
                        12L,
                        200L,
                        platformId,
                        "   ",
                        "Airport",
                        "   ",
                        100D,
                        false,
                        false)));

        String resolved = PidsDynamicTextResolver.resolve(
                "{vehicle_destination}|{vehicle_station}|{vehicle_next_platform}",
                "08:30",
                4,
                "Sunny",
                "Morning",
                "晴天",
                6,
                vehicle);

        assertEquals("   |   |   ", resolved);
    }

}
