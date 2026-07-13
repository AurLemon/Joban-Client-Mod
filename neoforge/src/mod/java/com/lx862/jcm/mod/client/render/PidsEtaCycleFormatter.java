package com.lx862.jcm.mod.client.render;

final class PidsEtaCycleFormatter {
    private PidsEtaCycleFormatter() {
    }

    static String getEtaDisplay(
            String destinationDisplay,
            long etaMillis,
            int carCount,
            boolean mixedCarLength,
            long gameTime) {
        String etaLabel = PidsEtaFormatter.formatForDestination(destinationDisplay, etaMillis);
        if (!mixedCarLength) {
            return etaLabel;
        }

        String carLabel = PidsEtaFormatter.formatCarForDestination(destinationDisplay, carCount);
        String[] cycle = new String[] {etaLabel, carLabel};
        int cycleIndex = (int) ((Math.max(0L, gameTime) / 80L) % cycle.length);
        return cycle[cycleIndex];
    }
}
