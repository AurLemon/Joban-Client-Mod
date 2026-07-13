package com.lx862.jcm.mod.util;

import com.lx862.jcm.mod.scripting.vehicle.VehicleMtrDataRegistry;
import java.util.Comparator;
import net.minecraft.core.BlockPos;
import org.mtr.client.MinecraftClientData;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Position;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;

public final class PidsPlatformResolver {
    private static final int SEARCH_RADIUS = 5;
    private static final int SEARCH_Y_OFFSET = 4;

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

        MinecraftClientData.getInstance().platformIdToPosition.long2ObjectEntrySet().stream()
                .filter(entry -> isWithinRange(anchor, entry.getValue()))
                .sorted(Comparator
                        .comparingLong((org.mtr.libraries.it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry<Position> entry) -> distanceSquared(anchor, entry.getValue()))
                        .thenComparingLong(org.mtr.libraries.it.unimi.dsi.fastutil.longs.Long2ObjectMap.Entry::getLongKey))
                .forEachOrdered(entry -> nearbyPlatformIds.add(entry.getLongKey()));

        return nearbyPlatformIds;
    }

    private static String blankToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
    }
}
