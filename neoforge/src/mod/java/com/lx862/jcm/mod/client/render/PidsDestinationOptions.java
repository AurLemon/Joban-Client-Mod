package com.lx862.jcm.mod.client.render;

import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;

public final class PidsDestinationOptions {
    private PidsDestinationOptions() {
    }

    public static String[] getStandardDestinationOptions(
            String routeNumber,
            String destination,
            boolean embedRouteIntoDestination,
            boolean showRouteBadge) {
        String[] destinationSplit = splitDestinationValues(destination);
        if (!embedRouteIntoDestination || showRouteBadge) {
            return destinationSplit;
        }

        String routeLabel = PidsRenderSupport.fallbackNullOnly(routeNumber, "");
        if (routeLabel.isEmpty()) {
            return destinationSplit;
        }

        if ("".equals(destination)) {
            return PidsRenderSupport.splitDisplayValuesPreserveEmpty(routeLabel);
        }

        String[] routeSplit = PidsRenderSupport.splitDisplayValuesPreserveEmpty(routeLabel);
        ObjectArrayList<String> combined = new ObjectArrayList<>();
        int destinationIndex = 0;
        int routeIndex = 0;
        while (true) {
            String next = String.format(
                    "%s %s",
                    routeSplit[routeIndex % routeSplit.length],
                    destinationSplit[destinationIndex % destinationSplit.length]);
            if (combined.contains(next)) {
                break;
            }
            combined.add(next);
            destinationIndex++;
            routeIndex++;
        }

        return combined.toArray(new String[0]);
    }

    private static String[] splitDestinationValues(String destination) {
        if (destination == null) {
            return new String[] {"?"};
        }

        String[] split = destination.split("\\|", -1);
        return split.length == 0 ? new String[] {""} : split;
    }
}
