package com.lx862.jcm.mod.scripting;

import com.lx862.jcm.mod.scripting.vehicle.VehicleDataCache;
import com.lx862.jcm.mod.shared.mtr.RouteInterchangeData;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import org.mtr.client.MinecraftClientData;
import org.mtr.core.data.Data;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Siding;
import org.mtr.core.data.SimplifiedRoute;
import org.mtr.core.data.Station;
import org.mtr.core.serializer.JsonReader;
import org.mtr.core.serializer.JsonWriter;
import org.mtr.core.serializer.SerializedDataBase;
import org.mtr.core.tool.Utilities;
import org.mtr.libraries.com.google.gson.JsonArray;
import org.mtr.libraries.com.google.gson.JsonObject;

public final class MTRDatasetHolder {
    public final List<Station> stations = new ArrayList<>();
    public final List<Platform> platforms = new ArrayList<>();
    public final List<SimplifiedRoute> routes = new ArrayList<>();
    public final List<Siding> sidings = new ArrayList<>();
    public final Map<Long, Map<String, List<RouteInterchangeData>>> connectingStationInterchangeMap = new HashMap<>();

    public final Map<Long, Station> stationIdMap = new HashMap<>();
    public final Map<Long, Platform> platformIdMap = new HashMap<>();
    public final Map<Long, SimplifiedRoute> routeIdMap = new HashMap<>();
    public final Map<Long, Siding> sidingIdMap = new HashMap<>();

    public MTRDatasetHolder() {
    }

    public MTRDatasetHolder(String json) {
        Data instance = MinecraftClientData.getInstance();
        JsonReader jsonReader = new JsonReader(Utilities.parseJson(json));

        jsonReader.iterateReaderArray("stations", () -> {}, reader -> stations.add(new Station(reader, instance)));
        jsonReader.iterateReaderArray("connectingStationInterchanges", () -> {}, reader -> {
            long stationId = reader.getLong("id", 0);
            Map<String, List<RouteInterchangeData>> interchangeForStations = new HashMap<>();

            reader.iterateReaderArray("connectingStations", () -> {}, elementReader -> {
                List<RouteInterchangeData> routeInterchanges = new ArrayList<>();
                String stationName = elementReader.getString("name", "");
                elementReader.iterateReaderArray("interchanges", () -> {}, interchangeReader -> {
                    routeInterchanges.add(new RouteInterchangeData(
                            interchangeReader.getInt("color", 0),
                            interchangeReader.getString("name", "")));
                });
                interchangeForStations.put(stationName, routeInterchanges);
            });

            connectingStationInterchangeMap.put(stationId, interchangeForStations);
        });
        jsonReader.iterateReaderArray("platforms", () -> {}, reader -> platforms.add(new Platform(reader, instance)));
        jsonReader.iterateReaderArray("routes", () -> {}, reader -> routes.add(new SimplifiedRoute(reader)));
        jsonReader.iterateReaderArray("sidings", () -> {}, reader -> sidings.add(new Siding(reader, instance)));
        generateIdMapCache();
    }

    public void generateIdMapCache() {
        stationIdMap.clear();
        platformIdMap.clear();
        routeIdMap.clear();
        sidingIdMap.clear();

        stations.forEach(station -> stationIdMap.put(station.getId(), station));
        platforms.forEach(platform -> platformIdMap.put(platform.getId(), platform));
        routes.forEach(route -> routeIdMap.put(route.getId(), route));
        sidings.forEach(siding -> sidingIdMap.put(siding.getId(), siding));
    }

    public void addStation(Station station) {
        if (station == null || stations.contains(station)) {
            return;
        }

        stations.add(station);
        Map<String, List<RouteInterchangeData>> connectingStations = new HashMap<>();
        station.getInterchangeStationNameToColorToRouteNamesMap(true).forEach((stationName, routeInterchanges) -> {
            if (stationName.equals(station.getName())) {
                return;
            }

            List<RouteInterchangeData> interchanges = new ArrayList<>();
            routeInterchanges.forEach((color, routesByName) -> routesByName.forEach(routeName -> interchanges.add(new RouteInterchangeData(color, routeName))));
            connectingStations.put(stationName, interchanges);
        });

        if (!connectingStations.isEmpty()) {
            connectingStationInterchangeMap.put(station.getId(), connectingStations);
        }
    }

    public void addPlatform(Platform platform) {
        if (platform != null && !platforms.contains(platform)) {
            platforms.add(platform);
        }
    }

    public void addSiding(Siding siding) {
        if (siding != null && !sidings.contains(siding)) {
            sidings.add(siding);
        }
    }

    public void addRoute(SimplifiedRoute route) {
        if (route != null && !routes.contains(route)) {
            routes.add(route);
        }
    }

    public String serialize() {
        JsonObject rootObject = new JsonObject();
        JsonArray stationsArray = new JsonArray();
        JsonArray platformsArray = new JsonArray();
        JsonArray routesArray = new JsonArray();
        JsonArray sidingsArray = new JsonArray();
        JsonArray connectingStationInterchangeArray = new JsonArray();

        stations.forEach(station -> addJsonObject(station, stationsArray));
        platforms.forEach(platform -> addJsonObject(platform, platformsArray));
        routes.forEach(route -> addJsonObject(route, routesArray));
        sidings.forEach(siding -> addJsonObject(siding, sidingsArray));

        connectingStationInterchangeMap.forEach((stationId, connectingStations) -> {
            JsonObject stationObject = new JsonObject();
            stationObject.addProperty("id", stationId);
            JsonArray connectingStationsArray = new JsonArray();

            connectingStations.forEach((stationName, interchanges) -> {
                JsonObject connectingStationObject = new JsonObject();
                connectingStationObject.addProperty("name", stationName);
                JsonArray interchangeArray = new JsonArray();
                interchanges.forEach(routeInterchange -> {
                    JsonObject interchangeObject = new JsonObject();
                    interchangeObject.addProperty("name", routeInterchange.name());
                    interchangeObject.addProperty("color", routeInterchange.color());
                    interchangeArray.add(interchangeObject);
                });
                connectingStationObject.add("interchanges", interchangeArray);
                connectingStationsArray.add(connectingStationObject);
            });

            stationObject.add("connectingStations", connectingStationsArray);
            connectingStationInterchangeArray.add(stationObject);
        });

        rootObject.add("stations", stationsArray);
        rootObject.add("platforms", platformsArray);
        rootObject.add("routes", routesArray);
        rootObject.add("sidings", sidingsArray);
        rootObject.add("connectingStationInterchanges", connectingStationInterchangeArray);
        return rootObject.toString();
    }

    public void addFrom(MTRDatasetHolder other) {
        mergeById(stations, other.stations, Station::getId);
        mergeById(platforms, other.platforms, Platform::getId);
        mergeById(routes, other.routes, SimplifiedRoute::getId);
        mergeById(sidings, other.sidings, Siding::getId);
        connectingStationInterchangeMap.putAll(other.connectingStationInterchangeMap);
        generateIdMapCache();
    }

    static <T> void mergeById(List<T> target, List<T> incoming, java.util.function.ToLongFunction<T> idExtractor) {
        for (T incomingValue : incoming) {
            long incomingId = idExtractor.applyAsLong(incomingValue);
            boolean replaced = false;
            for (int i = 0; i < target.size(); i++) {
                T existingValue = target.get(i);
                if (idExtractor.applyAsLong(existingValue) == incomingId) {
                    target.set(i, incomingValue);
                    replaced = true;
                    break;
                }
            }

            if (!replaced) {
                target.add(incomingValue);
            }
        }
    }

    private void addJsonObject(SerializedDataBase dataBase, JsonArray array) {
        JsonObject jsonObject = new JsonObject();
        JsonWriter jsonWriter = new JsonWriter(jsonObject);
        dataBase.serializeFullData(jsonWriter);
        array.add(jsonObject);
    }

    @Override
    public String toString() {
        return serialize();
    }
}
