package com.lx862.jcm.mod.util;

import com.lx862.jcm.mod.scripting.vehicle.VehicleMtrDataRegistry;
import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import java.util.function.UnaryOperator;
import java.util.Locale;
import org.mtr.client.MinecraftClientData;
import org.mtr.core.data.Platform;
import org.mtr.core.operation.ArrivalResponse;

public final class PidsDynamicTextResolver {
    private PidsDynamicTextResolver() {
    }

    public static String resolve(
            String text,
            String timeString,
            int worldDay,
            String weatherString,
            String timePeriod,
            String weatherChinString,
            int worldPlayerCount,
            VehicleRuntimeBridge.VehicleRuntimeState nearestVehicle) {
        return resolve(text, timeString, worldDay, weatherString, timePeriod, weatherChinString, worldPlayerCount, nearestVehicle, null);
    }

    public static String resolve(
            String text,
            String timeString,
            int worldDay,
            String weatherString,
            String timePeriod,
            String weatherChinString,
            int worldPlayerCount,
            VehicleRuntimeBridge.VehicleRuntimeState nearestVehicle,
            ArrivalResponse arrival) {
        return resolve(text, timeString, worldDay, weatherString, timePeriod, weatherChinString, worldPlayerCount, nearestVehicle, arrival, UnaryOperator.identity());
    }

    public static String resolve(
            String text,
            String timeString,
            int worldDay,
            String weatherString,
            String timePeriod,
            String weatherChinString,
            int worldPlayerCount,
            VehicleRuntimeBridge.VehicleRuntimeState nearestVehicle,
            ArrivalResponse arrival,
            UnaryOperator<String> displayName) {
        Platform arrivalPlatform = resolveArrivalPlatform(arrival);
        String vehicleRouteId = nearestVehicle == null ? fallbackArrivalRouteId(arrival) : Long.toString(nearestVehicle.thisRouteId());
        String vehicleSidingId = nearestVehicle == null ? "" : Long.toString(nearestVehicle.sidingId());
        String vehicleStopCount = nearestVehicle == null ? "0" : Integer.toString(nearestVehicle.stopCount());
        String vehicleRouteCount = nearestVehicle == null ? "0" : Integer.toString(nearestVehicle.routeCount());
        String vehicleCarCount = nearestVehicle == null ? fallbackArrivalCarCount(arrival) : Integer.toString(nearestVehicle.carCount());
        String vehicleSpeed = nearestVehicle == null ? "0.0" : String.format(Locale.ROOT, "%.1f", nearestVehicle.speedMetersPerSecond());
        String vehicleSpeedKmh = nearestVehicle == null ? "0.0" : String.format(Locale.ROOT, "%.1f", nearestVehicle.speedMetersPerSecond() * 3.6D);
        String vehicleManual = nearestVehicle != null && nearestVehicle.currentlyManual() ? "true" : "false";
        String vehicleManualAllowed = nearestVehicle != null && nearestVehicle.manualAllowed() ? "true" : "false";
        String vehicleManualToAutomaticTime = nearestVehicle == null ? "-1" : Integer.toString(nearestVehicle.manualToAutomaticTime());
        String vehicleOnRoute = nearestVehicle != null && nearestVehicle.onRoute() ? "true" : "false";
        String vehicleReversed = nearestVehicle != null && nearestVehicle.reversed() ? "true" : "false";
        String vehicleTerminating = nearestVehicle != null
                ? Boolean.toString(nearestVehicle.terminating())
                : Boolean.toString(arrival != null && arrival.getIsTerminating());
        String vehiclePowerLevel = nearestVehicle == null ? "0" : Integer.toString(nearestVehicle.powerLevel());
        String vehicleNotchPosition = nearestVehicle == null ? "0.00" : String.format(Locale.ROOT, "%.2f", nearestVehicle.powerLevel() / 5.0D);
        String vehicleAcceleration = nearestVehicle == null ? "0.0" : String.format(Locale.ROOT, "%.2f", nearestVehicle.acceleration());
        String vehicleDeceleration = nearestVehicle == null ? "0.0" : String.format(Locale.ROOT, "%.2f", nearestVehicle.deceleration());
        String vehicleMaxManualSpeed = nearestVehicle == null ? "0.0" : String.format(Locale.ROOT, "%.1f", nearestVehicle.maxManualSpeed());
        String vehicleDepartureIndex = nearestVehicle == null ? "0" : Long.toString(nearestVehicle.departureIndex());
        String vehicleDoorValue = nearestVehicle == null ? "0.0" : String.format(Locale.ROOT, "%.2f", nearestVehicle.doorValue());
        String vehicleDoorOpening = nearestVehicle != null && nearestVehicle.doorOpening() ? "true" : "false";
        String vehicleTotalDwellTime = nearestVehicle == null ? "-1" : Long.toString(nearestVehicle.totalDwellTime());
        String vehicleElapsedDwellTime = nearestVehicle == null ? "0" : Long.toString(nearestVehicle.elapsedDwellTime());
        String vehicleClientPlayerRiding = nearestVehicle != null && nearestVehicle.clientPlayerRiding() ? "true" : "false";
        String vehicleRailIndex = nearestVehicle == null ? "-1" : Integer.toString(nearestVehicle.railIndex());
        String vehicleRailSpeedLimitKmh = nearestVehicle == null ? "0.0" : String.format(Locale.ROOT, "%.1f", nearestVehicle.railSpeedLimitKmh());
        String vehicleRailSpeedLimitPerTick = nearestVehicle == null ? "0.000" : String.format(Locale.ROOT, "%.3f", nearestVehicle.railSpeedLimitPerTick());
        String vehiclePrimaryCarId = nearestVehicle == null ? "" : blankToEmpty(nearestVehicle.primaryCarVehicleId());
        String vehicleFirstCarLength = nearestVehicle == null ? "0.0" : String.format(Locale.ROOT, "%.2f", nearestVehicle.firstCarLength());
        String vehicleFirstCarWidth = nearestVehicle == null ? "0.0" : String.format(Locale.ROOT, "%.2f", nearestVehicle.firstCarWidth());
        String vehicleTransportMode = nearestVehicle == null ? "" : blankToEmpty(nearestVehicle.transportMode());
        String vehicleLeftDoorOpen = nearestVehicle != null && nearestVehicle.leftDoorOpen() ? "true" : "false";
        String vehicleRightDoorOpen = nearestVehicle != null && nearestVehicle.rightDoorOpen() ? "true" : "false";
        String vehicleFirstCarRailProgress = nearestVehicle == null ? "0.0" : String.format(Locale.ROOT, "%.2f", nearestVehicle.firstCarRailProgress());
        String vehicleLastCarRailProgress = nearestVehicle == null ? "0.0" : String.format(Locale.ROOT, "%.2f", nearestVehicle.lastCarRailProgress());
        VehicleRuntimeBridge.VehicleRuntimeStop nextStop = nearestVehicle == null ? null : selectDisplayStop(nearestVehicle);
        String vehiclePlatformId = nearestVehicle == null
                ? fallbackArrivalPlatformId(arrival)
                : getEffectivePlatformId(nearestVehicle, nextStop);
        String vehicleDestination = nextStop == null ? fallbackArrivalDestination(arrival) : getDisplayDestination(nextStop);
        String vehicleDestinationStation = nextStop == null ? "" : blankToEmpty(nextStop.destinationStationName());
        String vehicleStation = nextStop == null ? fallbackArrivalStation(arrival, arrivalPlatform) : blankToEmpty(nextStop.stationName());
        String vehicleNextPlatform = nextStop == null ? fallbackArrivalPlatform(arrival, arrivalPlatform) : getDisplayPlatform(nextStop);
        String vehicleTurnbackPlatform = nextStop != null && nextStop.turnbackPlatform() ? "true" : "false";
        String vehicleReverseAtPlatform = nextStop != null && nextStop.reverseAtPlatform() ? "true" : "false";
        String vehicleRoundUpRouteId = nextStop == null || nextStop.roundUpRouteId() == 0 ? "" : Long.toString(nextStop.roundUpRouteId());
        String vehicleRoundUpPlatformId = nextStop == null || nextStop.roundUpRoutePlatformId() == 0 ? "" : Long.toString(nextStop.roundUpRoutePlatformId());
        String vehicleRoundUpStation = nextStop == null ? "" : blankToEmpty(nextStop.roundUpRouteStationName());
        String vehicleRouteInterchangeCount = nextStop == null ? "0" : Integer.toString(nextStop.routeInterchanges().size());
        String vehicleConnectingInterchangeCount = nextStop == null ? "0" : Integer.toString(nextStop.connectingInterchangeCount());

        return text.replace("{time}", timeString)
                .replace("{day}", String.valueOf(worldDay))
                .replace("{weather}", weatherString)
                .replace("{time_period}", timePeriod)
                .replace("{weatherChin}", weatherChinString)
                .replace("{worldPlayer}", String.valueOf(worldPlayerCount))
                .replace("{vehicle_route_id}", vehicleRouteId)
                .replace("{vehicle_siding_id}", vehicleSidingId)
                .replace("{vehicle_platform_id}", vehiclePlatformId)
                .replace("{vehicle_stop_count}", vehicleStopCount)
                .replace("{vehicle_route_count}", vehicleRouteCount)
                .replace("{vehicle_car_count}", vehicleCarCount)
                .replace("{vehicle_speed}", vehicleSpeed)
                .replace("{vehicle_speed_kmh}", vehicleSpeedKmh)
                .replace("{vehicle_manual}", vehicleManual)
                .replace("{vehicle_manual_allowed}", vehicleManualAllowed)
                .replace("{vehicle_manual_to_automatic_time}", vehicleManualToAutomaticTime)
                .replace("{vehicle_on_route}", vehicleOnRoute)
                .replace("{vehicle_reversed}", vehicleReversed)
                .replace("{vehicle_terminating}", vehicleTerminating)
                .replace("{vehicle_power_level}", vehiclePowerLevel)
                .replace("{vehicle_notch_position}", vehicleNotchPosition)
                .replace("{vehicle_acceleration}", vehicleAcceleration)
                .replace("{vehicle_deceleration}", vehicleDeceleration)
                .replace("{vehicle_max_manual_speed}", vehicleMaxManualSpeed)
                .replace("{vehicle_departure_index}", vehicleDepartureIndex)
                .replace("{vehicle_door_value}", vehicleDoorValue)
                .replace("{vehicle_door_opening}", vehicleDoorOpening)
                .replace("{vehicle_total_dwell_time}", vehicleTotalDwellTime)
                .replace("{vehicle_elapsed_dwell_time}", vehicleElapsedDwellTime)
                .replace("{vehicle_client_player_riding}", vehicleClientPlayerRiding)
                .replace("{vehicle_rail_index}", vehicleRailIndex)
                .replace("{vehicle_rail_speed_limit_kmh}", vehicleRailSpeedLimitKmh)
                .replace("{vehicle_rail_speed_limit_per_tick}", vehicleRailSpeedLimitPerTick)
                .replace("{vehicle_primary_car_id}", vehiclePrimaryCarId)
                .replace("{vehicle_first_car_length}", vehicleFirstCarLength)
                .replace("{vehicle_first_car_width}", vehicleFirstCarWidth)
                .replace("{vehicle_transport_mode}", vehicleTransportMode)
                .replace("{vehicle_left_door_open}", vehicleLeftDoorOpen)
                .replace("{vehicle_right_door_open}", vehicleRightDoorOpen)
                .replace("{vehicle_first_car_rail_progress}", vehicleFirstCarRailProgress)
                .replace("{vehicle_last_car_rail_progress}", vehicleLastCarRailProgress)
                .replace("{vehicle_destination}", displayName.apply(vehicleDestination))
                .replace("{vehicle_destination_station}", displayName.apply(vehicleDestinationStation))
                .replace("{vehicle_station}", displayName.apply(vehicleStation))
                .replace("{vehicle_next_platform}", displayName.apply(vehicleNextPlatform))
                .replace("{vehicle_turnback_platform}", vehicleTurnbackPlatform)
                .replace("{vehicle_reverse_at_platform}", vehicleReverseAtPlatform)
                .replace("{vehicle_round_up_route_id}", vehicleRoundUpRouteId)
                .replace("{vehicle_round_up_platform_id}", vehicleRoundUpPlatformId)
                .replace("{vehicle_round_up_station}", displayName.apply(vehicleRoundUpStation))
                .replace("{vehicle_route_interchange_count}", vehicleRouteInterchangeCount)
                .replace("{vehicle_connecting_interchange_count}", vehicleConnectingInterchangeCount);
    }

    private static VehicleRuntimeBridge.VehicleRuntimeStop selectDisplayStop(VehicleRuntimeBridge.VehicleRuntimeState state) {
        return VehicleRuntimeBridge.VehicleRuntimeState.selectDisplayStop(
                state.stops(),
                state.fullStopsReady(),
                state.currentPlatformId(),
                state.railProgress());
    }

    public static VehicleRuntimeBridge.VehicleRuntimeStop selectDisplayStopForDebug(VehicleRuntimeBridge.VehicleRuntimeState state) {
        return state == null ? null : selectDisplayStop(state);
    }

    private static VehicleRuntimeBridge.VehicleRuntimeStop findEffectiveCurrentPlatformStop(
            VehicleRuntimeBridge.VehicleRuntimeState state) {
        return VehicleRuntimeBridge.VehicleRuntimeState.findEffectiveCurrentPlatformStop(
                state.stops(),
                state.currentPlatformId(),
                state.railProgress());
    }

    private static String getEffectivePlatformId(
            VehicleRuntimeBridge.VehicleRuntimeState state,
            VehicleRuntimeBridge.VehicleRuntimeStop displayStop) {
        if (state.hasStrictEffectiveCurrentPlatform()) {
            return Long.toString(state.currentPlatformId());
        }

        return displayStop == null || displayStop.platformId() == 0 ? "" : Long.toString(displayStop.platformId());
    }

    private static String blankToEmpty(String value) {
        return value == null ? "" : value;
    }

    private static Platform resolveArrivalPlatform(ArrivalResponse arrival) {
        if (arrival == null || arrival.getPlatformId() == 0) {
            return null;
        }
        return resolvePlatform(arrival.getPlatformId());
    }

    private static String fallbackArrivalRouteId(ArrivalResponse arrival) {
        return arrival == null || arrival.getRouteId() == 0 ? "" : Long.toString(arrival.getRouteId());
    }

    private static String fallbackArrivalPlatformId(ArrivalResponse arrival) {
        return arrival == null || arrival.getPlatformId() == 0 ? "" : Long.toString(arrival.getPlatformId());
    }

    private static String fallbackArrivalDestination(ArrivalResponse arrival) {
        return arrival == null ? "" : blankToEmpty(arrival.getDestination());
    }

    private static String fallbackArrivalStation(ArrivalResponse arrival, Platform arrivalPlatform) {
        String stationName = arrivalPlatform == null ? "" : getPlatformStationName(arrivalPlatform);
        if (!stationName.isEmpty()) {
            return stationName;
        }
        if (arrival == null) {
            return "";
        }
        return blankToEmpty(arrival.getPlatformName());
    }

    private static String fallbackArrivalPlatform(ArrivalResponse arrival, Platform arrivalPlatform) {
        if (arrivalPlatform != null) {
            String platformName = getPlatformDisplayName(arrivalPlatform);
            if (!platformName.isEmpty()) {
                return platformName;
            }
        }
        return arrival == null ? "" : blankToEmpty(arrival.getPlatformName());
    }

    private static String fallbackArrivalCarCount(ArrivalResponse arrival) {
        return arrival == null ? "0" : Integer.toString(arrival.getCarCount());
    }

    private static String getDisplayDestination(VehicleRuntimeBridge.VehicleRuntimeStop stop) {
        String customDestination = blankToEmpty(stop.customDestination());
        if (!customDestination.isEmpty()) {
            return customDestination;
        }
        String destination = blankToEmpty(stop.destination());
        if (!destination.isEmpty()) {
            return destination;
        }
        String destinationStationName = blankToEmpty(stop.destinationStationName());
        if (!destinationStationName.isEmpty()) {
            return destinationStationName;
        }
        return blankToEmpty(stop.stationName());
    }

    private static String getDisplayPlatform(VehicleRuntimeBridge.VehicleRuntimeStop stop) {
        if (stop.platformId() == 0) {
            return "";
        }

        Platform platform = resolvePlatform(stop.platformId());
        if (platform != null) {
            String platformName = getPlatformDisplayName(platform);
            if (!platformName.isEmpty()) {
                return platformName;
            }
        }

        return Long.toString(stop.platformId());
    }

    private static Platform resolvePlatform(long platformId) {
        return VehicleMtrDataRegistry.resolvePlatform(MinecraftClientData.getInstance(), platformId);
    }

    static String getPlatformDisplayName(Platform platform) {
        if (platform == null) {
            return "";
        }

        String platformName = blankToEmpty(platform.getName());
        if (!platformName.isEmpty()) {
            return platformName;
        }

        return blankToEmpty(platform.getStationName());
    }

    private static String getPlatformStationName(Platform platform) {
        return platform == null ? "" : blankToEmpty(platform.getStationName());
    }
}
