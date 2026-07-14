package com.lx862.jcm.mod.client.render;

final class PidsEtaFormatter {
    private PidsEtaFormatter() {
    }

    static String formatShortMillis(long etaMillis) {
        long etaSeconds = Math.max(0L, etaMillis / 1000L);
        if (etaSeconds <= 0L) {
            return "";
        }
        if (etaMillis <= 60_000L) {
            return etaSeconds + " sec";
        }

        long etaMinutes = etaSeconds / 60L;
        if (etaMillis <= 120_000L) {
            return etaMinutes + " min";
        }
        return etaMinutes + " mins";
    }

    static String formatShort(long etaSeconds) {
        return formatShortMillis(etaSeconds * 1000L);
    }

    static String formatForDestination(String destinationDisplay, long etaMillis) {
        long etaSeconds = Math.max(0L, etaMillis / 1000L);
        if (etaSeconds <= 0L) {
            return "";
        }

        boolean cjk = PidsTextLocaleSupport.isCjk(destinationDisplay);
        if (etaMillis <= 60_000L) {
            return cjk ? etaSeconds + " 秒" : etaSeconds + " sec";
        }

        long etaMinutes = etaSeconds / 60L;
        String minuteLabel = PidsTextLocaleSupport.useSimplifiedChinese() ? "分钟" : "分鐘";
        if (etaMillis <= 120_000L) {
            return cjk ? etaMinutes + " " + minuteLabel : etaMinutes + " min";
        }
        return cjk ? etaMinutes + " " + minuteLabel : etaMinutes + " mins";
    }

    static String formatCarForDestination(String destinationDisplay, int carCount) {
        boolean cjk = PidsTextLocaleSupport.isCjk(destinationDisplay);
        if (cjk) {
            return carCount + "卡";
        }
        return carCount + (carCount > 1 ? "-cars" : "-car");
    }
}
