package com.lx862.mtrscripting.mod.impl.mtr.pids;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.annotation.ValueNullable;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Route;
import org.mtr.core.data.SimplifiedRoute;
import org.mtr.core.operation.ArrivalResponse;
import org.mtr.core.operation.CarDetails;
import org.mtr.client.MinecraftClientData;
import org.mtr.data.ArrivalsCacheClient;

import java.util.ArrayList;
import java.util.List;

public class ArrivalWrapper {
    public final ArrivalResponse arrivalResponse;
    private final List<CarDetails> cars;
    private final SimplifiedRoute route;
    private final Platform platform;
    private final long millisOffset;

    @ApiInternal
    public ArrivalWrapper(ArrivalResponse arrivalResponse) {
        this.arrivalResponse = arrivalResponse;
        var data = MinecraftClientData.getInstance();
        route = data.simplifiedRouteIdMap.get(arrivalResponse.getRouteId());
        platform = data.platformIdMap.get(arrivalResponse.getPlatformId());
        millisOffset = ArrivalsCacheClient.INSTANCE.getMillisOffset();
        this.cars = new ArrayList<>();
        arrivalResponse.iterateCarDetails(cars::add);
    }

    public String destination() {
        return arrivalResponse.getDestination();
    }

    public long arrivalTime() {
        return arrivalResponse.getArrival() - millisOffset;
    }

    public boolean arrived() {
        return arrivalTime() <= System.currentTimeMillis();
    }

    public long departureTime() {
        return arrivalResponse.getDeparture() - millisOffset;
    }

    public boolean departed() {
        return departureTime() <= System.currentTimeMillis();
    }

    public long deviation() {
        return arrivalResponse.getDeviation();
    }

    public boolean realtime() {
        return arrivalResponse.getRealtime();
    }

    public long departureIndex() {
        return arrivalResponse.getDepartureIndex();
    }

    public boolean terminating() {
        return arrivalResponse.getIsTerminating();
    }

    public @ValueNullable SimplifiedRoute route() {
        return route;
    }

    public long routeId() {
        return arrivalResponse.getRouteId();
    }

    public String routeName() {
        return arrivalResponse.getRouteName();
    }

    public String routeNumber() {
        return arrivalResponse.getRouteNumber();
    }

    public int routeColor() {
        return arrivalResponse.getRouteColor();
    }

    public Route.CircularState circularState() {
        return arrivalResponse.getCircularState();
    }

    public @ValueNullable Platform platform() {
        return platform;
    }

    public long platformId() {
        return arrivalResponse.getPlatformId();
    }

    public String platformName() {
        return arrivalResponse.getPlatformName();
    }

    public int carCount() {
        return arrivalResponse.getCarCount();
    }

    public List<CarDetails> cars() {
        return cars;
    }
}
