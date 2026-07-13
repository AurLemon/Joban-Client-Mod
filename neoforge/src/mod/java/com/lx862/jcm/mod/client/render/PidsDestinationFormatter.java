package com.lx862.jcm.mod.client.render;

import org.mtr.core.data.Route;

final class PidsDestinationFormatter {
    private PidsDestinationFormatter() {
    }

    static String decorate(Route.CircularState circularState, boolean terminating, String destination) {
        boolean cjk = PidsTextLocaleSupport.isCjk(destination);
        if (circularState == Route.CircularState.CLOCKWISE) {
            return (cjk ? "順時針經" : "Clockwise via ") + destination;
        }
        if (circularState == Route.CircularState.ANTICLOCKWISE) {
            return (cjk ? "逆時針經" : "Anticlockwise via ") + destination;
        }
        return destination;
    }
}
