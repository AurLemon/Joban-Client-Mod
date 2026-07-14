package com.lx862.jcm.mod.client.render;

import org.mtr.core.data.Route;

final class PidsDestinationFormatter {
    private PidsDestinationFormatter() {
    }

    static String decorate(Route.CircularState circularState, boolean terminating, String destination) {
        boolean cjk = PidsTextLocaleSupport.isCjk(destination);
        String clockwise = PidsTextLocaleSupport.useSimplifiedChinese() ? "顺时针经" : "順時針經";
        String anticlockwise = PidsTextLocaleSupport.useSimplifiedChinese() ? "逆时针经" : "逆時針經";
        if (circularState == Route.CircularState.CLOCKWISE) {
            return (cjk ? clockwise : "Clockwise via ") + destination;
        }
        if (circularState == Route.CircularState.ANTICLOCKWISE) {
            return (cjk ? anticlockwise : "Anticlockwise via ") + destination;
        }
        return destination;
    }
}
