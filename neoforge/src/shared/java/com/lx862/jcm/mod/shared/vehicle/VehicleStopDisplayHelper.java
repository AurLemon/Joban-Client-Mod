package com.lx862.jcm.mod.shared.vehicle;

import java.util.List;

public final class VehicleStopDisplayHelper {
    private VehicleStopDisplayHelper() {
    }

    public static int findNextDisplayStopIndex(
            List<? extends StopView> stops,
            double railProgress,
            long currentPlatformId,
            double overrunTolerance) {
        if (stops.isEmpty()) {
            return 0;
        }

        int nextStopIndex = findRawNextStopIndex(stops, railProgress - overrunTolerance, currentPlatformId);
        int nextDisplayIndex = findNextNonSwitchoverStopIndex(stops, nextStopIndex);
        if (nextDisplayIndex != -1) {
            return nextDisplayIndex;
        }

        int effectiveCurrentPlatformIndex = findEffectiveCurrentPlatformStopIndex(stops, currentPlatformId, railProgress);
        if (effectiveCurrentPlatformIndex != -1) {
            return effectiveCurrentPlatformIndex;
        }

        int lastDisplayIndex = findLastNonSwitchoverStopIndex(stops);
        return lastDisplayIndex != -1 ? lastDisplayIndex : stops.size();
    }

    public static boolean hasEffectiveCurrentPlatformMatch(
            List<? extends StopView> stops,
            long currentPlatformId,
            double railProgress) {
        return findEffectiveCurrentPlatformStopIndex(stops, currentPlatformId, railProgress) != -1;
    }

    public static boolean hasSelectorCurrentPlatformMatch(
            List<? extends StopView> stops,
            long currentPlatformId,
            double railProgress) {
        if (currentPlatformId == 0) {
            return false;
        }

        boolean foundMatchingPlatformStop = false;
        boolean foundNonSwitchoverMatchingStop = false;
        for (StopView stop : stops) {
            if (stop.displayPlatformId() != currentPlatformId) {
                continue;
            }
            foundMatchingPlatformStop = true;
            if (stop.displayRouteSwitchover()) {
                continue;
            }
            foundNonSwitchoverMatchingStop = true;
            if (stop.displayDistance() < 0 || railProgress <= stop.displayDistance()) {
                return true;
            }
        }

        if (foundNonSwitchoverMatchingStop) {
            return false;
        }

        return !foundMatchingPlatformStop;
    }

    private static int findRawNextStopIndex(
            List<? extends StopView> stops,
            double railProgress,
            long currentPlatformId) {
        boolean distanceAvailable = !stops.isEmpty() && stops.get(0).displayDistance() >= 0;

        if (distanceAvailable) {
            int stopIndex = 0;
            for (StopView stop : stops) {
                if (railProgress > stop.displayDistance()) {
                    stopIndex++;
                } else {
                    break;
                }
            }
            return stopIndex;
        }

        if (currentPlatformId != 0) {
            for (int i = 0; i < stops.size(); i++) {
                if (stops.get(i).displayPlatformId() == currentPlatformId) {
                    return i;
                }
            }
        }

        return stops.size();
    }

    private static int findNextNonSwitchoverStopIndex(List<? extends StopView> stops, int startIndex) {
        if (startIndex < 0 || startIndex >= stops.size()) {
            return -1;
        }

        for (int i = startIndex; i < stops.size(); i++) {
            if (!stops.get(i).displayRouteSwitchover()) {
                return i;
            }
        }

        return -1;
    }

    private static int findLastNonSwitchoverStopIndex(List<? extends StopView> stops) {
        for (int i = stops.size() - 1; i >= 0; i--) {
            if (!stops.get(i).displayRouteSwitchover()) {
                return i;
            }
        }

        return -1;
    }

    private static int findEffectiveCurrentPlatformStopIndex(
            List<? extends StopView> stops,
            long currentPlatformId,
            double railProgress) {
        if (currentPlatformId == 0) {
            return -1;
        }

        int bestIndex = -1;
        double bestRemainingDistance = Double.POSITIVE_INFINITY;

        for (int i = 0; i < stops.size(); i++) {
            StopView stop = stops.get(i);
            if (stop.displayRouteSwitchover() || stop.displayPlatformId() != currentPlatformId) {
                continue;
            }

            if (stop.displayDistance() < 0) {
                if (bestIndex == -1) {
                    bestIndex = i;
                }
                continue;
            }

            double remainingDistance = stop.displayDistance() - railProgress;
            if (remainingDistance < 0) {
                continue;
            }

            if (bestIndex == -1 || remainingDistance < bestRemainingDistance) {
                bestIndex = i;
                bestRemainingDistance = remainingDistance;
            }
        }

        return bestIndex;
    }

    public interface StopView {
        long displayPlatformId();
        double displayDistance();
        boolean displayRouteSwitchover();
    }
}
