package com.lx862.jcm.mod.util;

import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;

public final class PidsVehicleSelector {
    private PidsVehicleSelector() {
    }

    public static VehicleRuntimeBridge.VehicleRuntimeState selectNearestVehicle(
            LongArrayList targetPlatforms,
            Collection<VehicleRuntimeBridge.VehicleRuntimeState> states) {
        MatchCandidate bestTargetCandidate = null;
        if (targetPlatforms != null && !targetPlatforms.isEmpty()) {
            for (long platformId : targetPlatforms) {
                MatchCandidate candidate = findBestVehicleByPlatformId(platformId, states);
                if (isBetterCandidate(candidate, bestTargetCandidate)) {
                    bestTargetCandidate = candidate;
                }
            }
        }

        if (bestTargetCandidate != null) {
            return bestTargetCandidate.state();
        }

        List<VehicleRuntimeBridge.VehicleRuntimeState> sortedStates = new ArrayList<>(states);
        sortedStates.sort(Comparator.comparingLong(VehicleRuntimeBridge.VehicleRuntimeState::vehicleId));
        return sortedStates.isEmpty() ? null : sortedStates.get(0);
    }

    private static MatchCandidate findBestVehicleByPlatformId(
            long platformId,
            Collection<VehicleRuntimeBridge.VehicleRuntimeState> states) {
        MatchCandidate bestCandidate = null;

        for (VehicleRuntimeBridge.VehicleRuntimeState state : states) {
            MatchCandidate currentPlatformCandidate = getCurrentPlatformCandidate(platformId, state);
            if (isBetterCandidate(currentPlatformCandidate, bestCandidate)) {
                bestCandidate = currentPlatformCandidate;
            }

            int nextStopIndex = VehicleRuntimeBridge.VehicleRuntimeState.findNextStopIndex(
                    state.stops(),
                    state.railProgress(),
                    state.currentPlatformId());
            int startIndex = nextStopIndex >= 0 ? nextStopIndex : 0;

            for (int i = startIndex; i < state.stops().size(); i++) {
                VehicleRuntimeBridge.VehicleRuntimeStop stop = state.stops().get(i);
                if (stop.routeSwitchover()) {
                    continue;
                }
                if (stop.platformId() == platformId) {
                    MatchCandidate upcomingStopCandidate = new MatchCandidate(
                            state,
                            MatchStrength.UPCOMING_STOP,
                            getRemainingDistance(state, stop),
                            i);
                    if (isBetterCandidate(upcomingStopCandidate, bestCandidate)) {
                        bestCandidate = upcomingStopCandidate;
                    }
                    break;
                }
            }
        }

        return bestCandidate;
    }

    private static MatchCandidate getCurrentPlatformCandidate(
            long platformId,
            VehicleRuntimeBridge.VehicleRuntimeState state) {
        if (state.currentPlatformId() != platformId || !state.hasSelectorCurrentPlatformMatch()) {
            return null;
        }

        MatchCandidate bestEffectiveCandidate = null;
        for (int i = 0; i < state.stops().size(); i++) {
            VehicleRuntimeBridge.VehicleRuntimeStop stop = state.stops().get(i);
            if (stop.platformId() != platformId || stop.routeSwitchover()) {
                continue;
            }
            double remainingDistance = getRemainingDistance(state, stop);
            if (stop.distance() >= 0 && remainingDistance == 0D && state.railProgress() > stop.distance()) {
                continue;
            }
            MatchCandidate candidate = new MatchCandidate(
                    state,
                    MatchStrength.CURRENT_PLATFORM,
                    remainingDistance,
                    i);
            if (isBetterCandidate(candidate, bestEffectiveCandidate)) {
                bestEffectiveCandidate = candidate;
            }
        }

        if (bestEffectiveCandidate != null) {
            return bestEffectiveCandidate;
        }

        return new MatchCandidate(state, MatchStrength.DETACHED_CURRENT_PLATFORM, Double.POSITIVE_INFINITY, Integer.MAX_VALUE);
    }

    private static double getRemainingDistance(
            VehicleRuntimeBridge.VehicleRuntimeState state,
            VehicleRuntimeBridge.VehicleRuntimeStop stop) {
        return stop.distance() < 0 ? Double.POSITIVE_INFINITY : Math.max(0D, stop.distance() - state.railProgress());
    }

    private static boolean isBetterCandidate(MatchCandidate candidate, MatchCandidate currentBest) {
        if (candidate == null) {
            return false;
        }
        if (currentBest == null) {
            return true;
        }
        if (candidate.strength() != currentBest.strength()) {
            return candidate.strength().priority < currentBest.strength().priority;
        }
        int distanceCompare = Double.compare(candidate.remainingDistance(), currentBest.remainingDistance());
        if (distanceCompare != 0) {
            return distanceCompare < 0;
        }
        if (candidate.stopIndex() != currentBest.stopIndex()) {
            return candidate.stopIndex() < currentBest.stopIndex();
        }
        return candidate.state().vehicleId() < currentBest.state().vehicleId();
    }

    private record MatchCandidate(
            VehicleRuntimeBridge.VehicleRuntimeState state,
            MatchStrength strength,
            double remainingDistance,
            int stopIndex) {
    }

    private enum MatchStrength {
        CURRENT_PLATFORM(0),
        UPCOMING_STOP(1),
        DETACHED_CURRENT_PLATFORM(2);

        private final int priority;

        MatchStrength(int priority) {
            this.priority = priority;
        }
    }
}
