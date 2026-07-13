package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.scripting.MTRDatasetHolder;
import com.lx862.jcm.mod.shared.mtr.RouteStopsData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopData;
import com.lx862.jcm.mod.shared.mtr.SimplifiedStopsData;
import java.util.ArrayList;
import java.util.List;
import java.util.function.LongPredicate;
import org.mtr.client.MinecraftClientData;

public final class MissingMtrDataRequestPlanner {
    private MissingMtrDataRequestPlanner() {
    }

    public static MissingIds compute(SimplifiedStopsData data, long sidingId, MTRDatasetHolder cache) {
        List<Long> stationIds = new ArrayList<>();
        List<Long> routeIds = new ArrayList<>();
        List<Long> platformIds = new ArrayList<>();
        List<Long> sidingIds = new ArrayList<>();

        for (RouteStopsData routeStopsData : data.routeStopsData) {
            addIfMissing(routeIds, routeStopsData.routeId);
            for (SimplifiedStopData stop : routeStopsData.stops) {
                addIfMissing(stationIds, stop.stationId);
                addIfMissing(platformIds, stop.platformId);
            }
        }

        addIfMissing(sidingIds, sidingId);
        stationIds.removeIf(id -> cache.stationIdMap.containsKey(id));
        routeIds.removeIf(id -> cache.routeIdMap.containsKey(id));
        platformIds.removeIf(id -> cache.platformIdMap.containsKey(id));
        sidingIds.removeIf(id -> cache.sidingIdMap.containsKey(id));

        return new MissingIds(toLongArray(stationIds), toLongArray(sidingIds), toLongArray(routeIds), toLongArray(platformIds));
    }

    public static MissingIds filterResolvedByLiveData(MissingIds missingIds, MinecraftClientData clientData) {
        return new MissingIds(
                filterIds(missingIds.stationIds(), id -> clientData.stationIdMap.get(id) == null),
                filterIds(missingIds.sidingIds(), id -> clientData.sidingIdMap.get(id) == null),
                filterIds(missingIds.routeIds(), id -> clientData.simplifiedRouteIdMap.get(id) == null),
                filterIds(missingIds.platformIds(), id -> clientData.platformIdMap.get(id) == null));
    }

    private static void addIfMissing(List<Long> values, long id) {
        if (id > 0 && !values.contains(id)) {
            values.add(id);
        }
    }

    private static long[] toLongArray(List<Long> values) {
        long[] array = new long[values.size()];
        for (int i = 0; i < values.size(); i++) {
            array[i] = values.get(i);
        }
        return array;
    }

    private static long[] filterIds(long[] ids, LongPredicate shouldKeep) {
        List<Long> filteredIds = new ArrayList<>();
        for (long id : ids) {
            if (shouldKeep.test(id)) {
                filteredIds.add(id);
            }
        }
        return toLongArray(filteredIds);
    }

    public record MissingIds(long[] stationIds, long[] sidingIds, long[] routeIds, long[] platformIds) {
        public boolean isEmpty() {
            return stationIds.length == 0 && sidingIds.length == 0 && routeIds.length == 0 && platformIds.length == 0;
        }
    }
}
