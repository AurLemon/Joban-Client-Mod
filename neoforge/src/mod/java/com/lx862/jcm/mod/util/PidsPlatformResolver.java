package com.lx862.jcm.mod.util;

import com.lx862.jcm.mod.scripting.vehicle.VehicleMtrDataRegistry;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Constructor;
import java.lang.reflect.Method;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.core.BlockPos;
import org.mtr.client.MinecraftClientData;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Position;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;

public final class PidsPlatformResolver {
    private static final int SEARCH_RADIUS = 5;
    private static final int SEARCH_Y_OFFSET = 4;
    private static final Constructor<?> BLOCK_POS_CONSTRUCTOR = resolveBlockPosConstructor();
    private static final Method FIND_CLOSE_PLATFORM_METHOD = resolveFindClosePlatformMethod();

    private PidsPlatformResolver() {
    }

    public static LongArrayList resolvePlatformIds(BlockPos blockPos, LongAVLTreeSet configuredPlatformIds) {
        return resolvePlatformIdsFromPosition(new Position(blockPos.getX(), blockPos.getY(), blockPos.getZ()), configuredPlatformIds);
    }

    public static LongArrayList resolvePlatformIdsFromPosition(Position anchorPosition, LongAVLTreeSet configuredPlatformIds) {
        LongArrayList resolvedPlatformIds = new LongArrayList();
        if (configuredPlatformIds != null && !configuredPlatformIds.isEmpty()) {
            configuredPlatformIds.forEach((long platformId) -> resolvedPlatformIds.add(platformId));
            return resolvedPlatformIds;
        }

        return findNearbyPlatformIdsOrdered(anchorPosition);
    }

    public static LongAVLTreeSet findNearbyPlatforms(BlockPos blockPos) {
        return findNearbyPlatformsFromPosition(new Position(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
    }

    public static LongAVLTreeSet findNearbyPlatformsFromPosition(Position blockPosition) {
        LongAVLTreeSet nearbyPlatformIds = new LongAVLTreeSet();
        findNearbyPlatformIdsOrdered(blockPosition).forEach((long platformId) -> nearbyPlatformIds.add(platformId));
        return nearbyPlatformIds;
    }

    public static LongAVLTreeSet getSelectablePlatforms(BlockPos blockPos, LongAVLTreeSet selectedPlatformIds) {
        LongAVLTreeSet selectablePlatforms = findNearbyPlatforms(blockPos);
        if (selectedPlatformIds != null) {
            selectablePlatforms.addAll(selectedPlatformIds);
        }
        return selectablePlatforms;
    }

    public static Platform resolvePlatform(long platformId) {
        return VehicleMtrDataRegistry.resolvePlatform(MinecraftClientData.getInstance(), platformId);
    }

    public static String getPlatformDisplayName(long platformId) {
        return getPlatformDisplayName(resolvePlatform(platformId));
    }

    public static String getPlatformDisplayName(Platform platform) {
        String platformName = blankToNull(platform == null ? null : platform.getName());
        if (platformName != null) {
            return platformName;
        }

        String stationName = blankToNull(platform == null ? null : platform.getStationName());
        return stationName == null ? "" : stationName;
    }

    public static String getNearestStationName(BlockPos blockPos) {
        LongArrayList nearbyPlatforms = findNearbyPlatformIdsOrdered(new Position(blockPos.getX(), blockPos.getY(), blockPos.getZ()));
        if (nearbyPlatforms.isEmpty()) {
            return null;
        }

        Platform platform = resolvePlatform(nearbyPlatforms.getLong(0));
        return blankToNull(platform == null ? null : platform.getStationName());
    }

    public static String describePlatform(long platformId) {
        Platform platform = resolvePlatform(platformId);
        if (platform == null) {
            return Long.toString(platformId);
        }

        String stationName = blankToNull(platform.getStationName());
        String platformName = blankToNull(platform.getName());
        if (stationName != null && platformName != null) {
            return stationName + " - " + platformName + " (" + platformId + ")";
        }

        String fallback = platformName != null ? platformName : stationName;
        return fallback == null ? Long.toString(platformId) : fallback + " (" + platformId + ")";
    }

    private static boolean isWithinRange(Position anchor, Position target) {
        return Math.abs(anchor.getX() - target.getX()) <= SEARCH_RADIUS
                && Math.abs(anchor.getY() - target.getY()) <= SEARCH_RADIUS
                && Math.abs(anchor.getZ() - target.getZ()) <= SEARCH_RADIUS;
    }

    private static long distanceSquared(Position anchor, Position target) {
        long xDiff = anchor.getX() - target.getX();
        long yDiff = anchor.getY() - target.getY();
        long zDiff = anchor.getZ() - target.getZ();
        return xDiff * xDiff + yDiff * yDiff + zDiff * zDiff;
    }

    private static LongArrayList findNearbyPlatformIdsOrdered(Position blockPosition) {
        Position anchor = new Position(blockPosition.getX(), blockPosition.getY() - SEARCH_Y_OFFSET, blockPosition.getZ());
        LongArrayList nearbyPlatformIds = new LongArrayList();
        invokeFindClosePlatform(anchor, nearbyPlatformIds);
        if (!nearbyPlatformIds.isEmpty()) {
            return nearbyPlatformIds;
        }

        MinecraftClientData clientData = MinecraftClientData.getInstance();
        Map<Long, Position> candidatePositions = new LinkedHashMap<>();

        clientData.platformIdToPosition.long2ObjectEntrySet().forEach(entry -> candidatePositions.put(entry.getLongKey(), entry.getValue()));
        clientData.platformIdMap.forEach((platformId, platform) -> addPlatformCenter(candidatePositions, platformId, platform));
        VehicleMtrDataRegistry.mtrData.platformIdMap.forEach((platformId, platform) -> addPlatformCenter(candidatePositions, platformId, platform));

        candidatePositions.entrySet().stream()
                .filter(entry -> isWithinRange(anchor, entry.getValue()))
                .sorted(Comparator
                        .comparingLong((Map.Entry<Long, Position> entry) -> distanceSquared(anchor, entry.getValue()))
                        .thenComparingLong(Map.Entry::getKey))
                .forEachOrdered(entry -> nearbyPlatformIds.add(entry.getKey()));

        return nearbyPlatformIds;
    }

    private static void addPlatformCenter(Map<Long, Position> candidatePositions, long platformId, Platform platform) {
        if (platformId <= 0 || platform == null || candidatePositions.containsKey(platformId)) {
            return;
        }

        Position center = platform.getMidPosition();
        if (center != null) {
            candidatePositions.put(platformId, center);
        }
    }

    private static String blankToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }

    private static Constructor<?> resolveBlockPosConstructor() {
        try {
            return Class.forName("net.minecraft.core.BlockPos").getConstructor(int.class, int.class, int.class);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    private static Method resolveFindClosePlatformMethod() {
        try {
            return Class.forName("org.mtr.MTRClient").getMethod("findClosePlatform", BlockPos.class, int.class, java.util.function.Consumer.class);
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }

    private static void invokeFindClosePlatform(Position anchor, LongArrayList nearbyPlatformIds) {
        if (BLOCK_POS_CONSTRUCTOR == null || FIND_CLOSE_PLATFORM_METHOD == null) {
            return;
        }
        try {
            Object anchorBlockPos = BLOCK_POS_CONSTRUCTOR.newInstance((int) anchor.getX(), (int) anchor.getY(), (int) anchor.getZ());
            FIND_CLOSE_PLATFORM_METHOD.invoke(null, anchorBlockPos, SEARCH_RADIUS, (java.util.function.Consumer<Platform>) platform -> nearbyPlatformIds.add(platform.getId()));
        } catch (InstantiationException | IllegalAccessException | InvocationTargetException ignored) {
        }
    }
}
