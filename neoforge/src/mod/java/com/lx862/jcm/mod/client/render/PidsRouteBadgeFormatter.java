package com.lx862.jcm.mod.client.render;

final class PidsRouteBadgeFormatter {
    private PidsRouteBadgeFormatter() {
    }

    static String format(String routeNumber) {
        return PidsRenderSupport.fallbackNullOnly(routeNumber, "?");
    }
}
