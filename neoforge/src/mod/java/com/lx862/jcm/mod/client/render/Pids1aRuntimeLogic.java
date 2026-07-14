package com.lx862.jcm.mod.client.render;

import java.util.ArrayList;
import java.util.List;
import org.mtr.core.data.Route;

final class Pids1aRuntimeLogic {
    static final int MAX_ROWS = 3;

    private Pids1aRuntimeLogic() {
    }

    static String[] getDestinationOptions(String routeNumber, String routeName, String destination, Route.CircularState circularState) {
        String[] routeSplit = splitOrDefault(PidsRenderSupport.fallback(routeNumber, ""), "");
        String[] destinationSplit = splitOrDefault(PidsRenderSupport.fallbackNullOnly(destination, "?"), "");
        String[] circularPrefixSplit = getCircularPrefixSplit(circularState);
        int sequenceLength = lcm(routeSplit.length, lcm(destinationSplit.length, circularPrefixSplit.length));
        List<String> combined = new ArrayList<>(sequenceLength);

        for (int i = 0; i < sequenceLength; i++) {
            String route = routeSplit[i % routeSplit.length];
            String prefix = circularPrefixSplit[i % circularPrefixSplit.length];
            String destinationPart = destinationSplit[i % destinationSplit.length].trim();
            combined.add((route + " " + prefix + destinationPart).trim());
        }

        return combined.toArray(new String[0]);
    }

    static String getEtaCycle(long arrivalMillis, long millisOffset, long nowMillis) {
        long etaMillis = ArrivalTimeSupport.remainingMillis(arrivalMillis, millisOffset, nowMillis);
        long etaSeconds = Math.max(0L, etaMillis / 1000L);
        String minuteLabel = PidsTextLocaleSupport.useSimplifiedChinese() ? "分钟" : "分鐘";
        if (etaSeconds <= 0L) {
            return "";
        }
        if (etaMillis <= 60_000L) {
            return etaSeconds + " 秒|" + etaSeconds + " sec";
        }
        long etaMinutes = etaSeconds / 60L;
        if (etaMillis <= 120_000L) {
            return etaMinutes + " " + minuteLabel + "|" + etaMinutes + " min";
        }
        return etaMinutes + " " + minuteLabel + "|" + etaMinutes + " mins";
    }

    static String getCarCycle(int carCount) {
        if (carCount <= 1) {
            return carCount + "卡|" + carCount + "-car";
        }
        return carCount + "卡|" + carCount + "-cars";
    }

    private static String[] getCircularPrefixSplit(Route.CircularState circularState) {
        String clockwise = PidsTextLocaleSupport.useSimplifiedChinese() ? "顺时针经" : "順時針經";
        String anticlockwise = PidsTextLocaleSupport.useSimplifiedChinese() ? "逆时针经" : "逆時針經";
        return switch (circularState) {
            case CLOCKWISE -> new String[]{clockwise, "Clockwise via "};
            case ANTICLOCKWISE -> new String[]{anticlockwise, "Anticlockwise via "};
            default -> new String[]{""};
        };
    }

    private static String[] splitOrDefault(String value, String fallback) {
        String[] split = PidsRenderSupport.splitCycleValues(value);
        return split.length == 0 ? new String[]{fallback} : split;
    }

    private static int lcm(int left, int right) {
        return left / gcd(left, right) * right;
    }

    private static int gcd(int left, int right) {
        int a = Math.max(1, left);
        int b = Math.max(1, right);
        while (b != 0) {
            int next = a % b;
            a = b;
            b = next;
        }
        return a;
    }
}
