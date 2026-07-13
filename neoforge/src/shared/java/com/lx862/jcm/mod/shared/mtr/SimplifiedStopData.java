package com.lx862.jcm.mod.shared.mtr;

public final class SimplifiedStopData {
    public final long stationId;
    public final long platformId;
    public final double distance;
    public final String destination;
    public final String customDestination;
    public final boolean turnbackPlatform;
    public final boolean routeSwitchover;

    public SimplifiedStopData(
            String destination,
            String customDestination,
            long stationId,
            long platformId,
            double distance,
            boolean turnbackPlatform,
            boolean routeSwitchover) {
        this.stationId = stationId;
        this.platformId = platformId;
        this.distance = distance;
        this.destination = destination;
        this.customDestination = customDestination;
        this.turnbackPlatform = turnbackPlatform;
        this.routeSwitchover = routeSwitchover;
    }

    @Override
    public String toString() {
        return String.format(
                "SimplifiedStopData[stationId=%d,platformId=%d,distance=%f,destination=%s,turnbackPlatform=%s,routeSwitchover=%s]",
                stationId,
                platformId,
                distance,
                destination,
                turnbackPlatform,
                routeSwitchover);
    }
}
