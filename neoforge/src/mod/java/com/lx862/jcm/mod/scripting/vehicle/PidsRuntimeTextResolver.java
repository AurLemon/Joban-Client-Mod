package com.lx862.jcm.mod.scripting.vehicle;

import com.lx862.jcm.mod.util.PidsDynamicTextResolver;
import com.lx862.jcm.mod.util.PidsPlatformResolver;
import com.lx862.jcm.mod.util.PidsVehicleSelector;
import java.util.function.UnaryOperator;
import java.util.Collection;
import org.mtr.core.data.Position;
import org.mtr.core.operation.ArrivalResponse;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;

public final class PidsRuntimeTextResolver {
    private PidsRuntimeTextResolver() {
    }

    public static String resolve(
            String text,
            Position anchorPosition,
            LongAVLTreeSet configuredPlatformIds,
            long dayTime,
            boolean raining,
            boolean thundering,
            int playerCount,
            Collection<VehicleRuntimeBridge.VehicleRuntimeState> runtimeStates) {
        return resolve(text, anchorPosition, configuredPlatformIds, dayTime, raining, thundering, playerCount, runtimeStates, null);
    }

    public static String resolve(
            String text,
            Position anchorPosition,
            LongAVLTreeSet configuredPlatformIds,
            long dayTime,
            boolean raining,
            boolean thundering,
            int playerCount,
            Collection<VehicleRuntimeBridge.VehicleRuntimeState> runtimeStates,
            ArrivalResponse arrival) {
        return resolve(text, anchorPosition, configuredPlatformIds, dayTime, raining, thundering, playerCount, runtimeStates, arrival, UnaryOperator.identity());
    }

    public static String resolve(
            String text,
            Position anchorPosition,
            LongAVLTreeSet configuredPlatformIds,
            long dayTime,
            boolean raining,
            boolean thundering,
            int playerCount,
            Collection<VehicleRuntimeBridge.VehicleRuntimeState> runtimeStates,
            ArrivalResponse arrival,
            UnaryOperator<String> displayName) {
        if (text.isEmpty()) {
            return text;
        }

        long time = dayTime + 6000L;
        long hours = time / 1000L;
        long minutes = Math.round((time - hours * 1000L) / 16.8D);
        String timeString = String.format("%02d:%02d", hours % 24L, minutes % 60L);
        String weatherString = raining ? "Raining" : thundering ? "Thundering" : "Sunny";
        String weatherChinString = raining ? "下雨" : thundering ? "雷暴" : "晴天";
        int worldDay = (int) (dayTime / 24000L);
        String timeGreetings = time >= 6000L && time <= 12000L ? "Morning" : time >= 12000L && time <= 18000L ? "Afternoon" : "Night";
        LongArrayList targetPlatforms = PidsPlatformResolver.resolvePlatformIdsFromPosition(anchorPosition, configuredPlatformIds);
        VehicleRuntimeBridge.VehicleRuntimeState nearestVehicle = PidsVehicleSelector.selectNearestVehicle(targetPlatforms, runtimeStates);
        return PidsDynamicTextResolver.resolve(
                text,
                timeString,
                worldDay,
                weatherString,
                timeGreetings,
                weatherChinString,
                playerCount,
                nearestVehicle,
                arrival,
                displayName);
    }
}
