package com.lx862.jcm.mod.shared.vehicle;

import java.util.List;

public final class VehicleRouteResolutionHelper {
    private VehicleRouteResolutionHelper() {
    }

    public static long resolveCurrentRouteId(
            long fallbackRouteId,
            List<? extends RouteStopView> stops,
            boolean fullStopsReady,
            long currentPlatformId,
            double railProgress) {
        if (stops.isEmpty()) {
            return fallbackRouteId;
        }

        boolean limitedFallback = !fullStopsReady;
        boolean distanceAvailable = stops.get(0).displayDistance() >= 0;
        RouteStopView displayStop = selectDisplayStop(stops, fullStopsReady, currentPlatformId, railProgress);
        if (displayStop != null && displayStop.routeId() != 0) {
            return displayStop.routeId();
        }

        if (limitedFallback && !distanceAvailable) {
            return fallbackRouteId;
        }

        RouteStopView lastDisplayStop = findLastNonSwitchoverStop(stops);
        if (lastDisplayStop != null && lastDisplayStop.routeId() != 0) {
            return lastDisplayStop.routeId();
        }

        for (RouteStopView stop : stops) {
            if (!stop.displayRouteSwitchover() && stop.routeId() != 0) {
                return stop.routeId();
            }
        }

        for (RouteStopView stop : stops) {
            if (stop.routeId() != 0) {
                return stop.routeId();
            }
        }

        return fallbackRouteId;
    }

    public static <T extends RouteStopView> T selectDisplayStop(
            List<T> stops,
            boolean fullStopsReady,
            long currentPlatformId,
            double railProgress) {
        if (stops.isEmpty()) {
            return null;
        }

        boolean limitedFallback = !fullStopsReady;
        boolean distanceAvailable = stops.get(0).displayDistance() >= 0;

        int nextStopIndex = findRawNextStopIndex(stops, railProgress, currentPlatformId);
        T nextDisplayStop = findNextNonSwitchoverStop(stops, nextStopIndex);
        if (nextDisplayStop != null) {
            return nextDisplayStop;
        }

        int effectiveCurrentPlatformIndex =
                findEffectiveCurrentPlatformStopIndex(stops, currentPlatformId, railProgress);
        if (effectiveCurrentPlatformIndex != -1) {
            return stops.get(effectiveCurrentPlatformIndex);
        }

        if (limitedFallback && !distanceAvailable) {
            T firstDisplayStop = findNextNonSwitchoverStop(stops, 0);
            if (firstDisplayStop != null && stops.get(0).displayRouteSwitchover()) {
                return firstDisplayStop;
            }
            return null;
        }

        T lastDisplayStop = findLastNonSwitchoverStop(stops);
        if (lastDisplayStop != null) {
            return lastDisplayStop;
        }

        return stops.get(0);
    }

    public static <T extends RouteStopView> T findNextNonSwitchoverStop(List<T> stops, int startIndex) {
        if (startIndex < 0 || startIndex >= stops.size()) {
            return null;
        }

        for (int i = startIndex; i < stops.size(); i++) {
            T stop = stops.get(i);
            if (!stop.displayRouteSwitchover()) {
                return stop;
            }
        }

        return null;
    }

    public static <T extends RouteStopView> T findLastNonSwitchoverStop(List<T> stops) {
        for (int i = stops.size() - 1; i >= 0; i--) {
            T stop = stops.get(i);
            if (!stop.displayRouteSwitchover()) {
                return stop;
            }
        }

        return null;
    }

    private static int findRawNextStopIndex(
            List<? extends RouteStopView> stops,
            double railProgress,
            long currentPlatformId) {
        boolean distanceAvailable = !stops.isEmpty() && stops.get(0).displayDistance() >= 0;

        if (distanceAvailable) {
            int stopIndex = 0;
            for (RouteStopView stop : stops) {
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

        return -1;
    }

    private static int findEffectiveCurrentPlatformStopIndex(
            List<? extends RouteStopView> stops,
            long currentPlatformId,
            double railProgress) {
        if (currentPlatformId == 0) {
            return -1;
        }

        int bestIndex = -1;
        double bestRemainingDistance = Double.POSITIVE_INFINITY;
        for (int i = 0; i < stops.size(); i++) {
            RouteStopView stop = stops.get(i);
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

    public interface RouteStopView extends VehicleStopDisplayHelper.StopView {
        long routeId();
    }
}
