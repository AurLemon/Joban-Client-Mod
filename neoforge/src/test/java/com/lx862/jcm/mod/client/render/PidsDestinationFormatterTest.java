package com.lx862.jcm.mod.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.mtr.core.data.Route;

class PidsDestinationFormatterTest {

    @Test
    void formatsCircularAndTerminatingDestinationLabelsLikeLegacyBehavior() {
        assertEquals(
                "Clockwise via Airport",
                PidsDestinationFormatter.decorate(Route.CircularState.CLOCKWISE, false, "Airport"));
        assertEquals(
                "順時針經機場",
                PidsDestinationFormatter.decorate(Route.CircularState.CLOCKWISE, false, "機場"));
        assertEquals(
                "Anticlockwise via Depot",
                PidsDestinationFormatter.decorate(Route.CircularState.ANTICLOCKWISE, false, "Depot"));
        assertEquals(
                "逆時針經博覽館",
                PidsDestinationFormatter.decorate(Route.CircularState.ANTICLOCKWISE, false, "博覽館"));
        assertEquals(
                "Central",
                PidsDestinationFormatter.decorate(Route.CircularState.NONE, true, "Central"));
        assertEquals(
                "Harbor",
                PidsDestinationFormatter.decorate(Route.CircularState.NONE, false, "Harbor"));
    }
}
