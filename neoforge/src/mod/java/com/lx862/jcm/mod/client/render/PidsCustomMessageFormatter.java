package com.lx862.jcm.mod.client.render;

import org.mtr.core.operation.ArrivalResponse;

final class PidsCustomMessageFormatter {

    private PidsCustomMessageFormatter() {
    }

    static String decorate(String rowText, ArrivalResponse arrival, boolean pids1a) {
        if (!pids1a && arrival != null) {
            return PidsDestinationFormatter.decorate(arrival.getCircularState(), arrival.getIsTerminating(), rowText);
        }
        return rowText;
    }
}
