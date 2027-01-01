package com.lx862.jcm.mod.client.render;

import net.minecraft.network.chat.Component;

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
        boolean minutes = etaSeconds >= 60;
        String key = minutes ? "gui.mtr.arrival_min" : "gui.mtr.arrival_sec";
        long value = minutes ? etaSeconds / 60 : etaSeconds;
        String unit = minutes ? (value == 1 ? "min" : "mins") : "sec";
        if (cjk) {
            key += "_cjk";
            unit = minutes ? (PidsTextLocaleSupport.useSimplifiedChinese() ? "分钟" : "分鐘") : "秒";
        }
        if (PidsTextLocaleSupport.getLanguageCode() == null) {
            return value + " " + unit;
        }
        return Component.translatableWithFallback(key, "%s " + unit, value).getString();
    }

    static String formatCarForDestination(String destinationDisplay, int carCount) {
        boolean cjk = PidsTextLocaleSupport.isCjk(destinationDisplay);
        if (cjk) {
            return carCount + "卡";
        }
        return carCount + (carCount > 1 ? "-cars" : "-car");
    }
}
