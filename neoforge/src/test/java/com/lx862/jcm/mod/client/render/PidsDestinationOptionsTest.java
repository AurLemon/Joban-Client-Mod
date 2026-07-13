package com.lx862.jcm.mod.client.render;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;

import org.junit.jupiter.api.Test;

class PidsDestinationOptionsTest {

    @Test
    void embedsRouteNumberIntoDestinationWhenRouteBadgeHidden() {
        assertArrayEquals(
                new String[] {"AEL Airport", "EAL Expo"},
                PidsDestinationOptions.getStandardDestinationOptions("AEL|EAL", "Airport|Expo", true, false));
    }

    @Test
    void preservesWhitespaceOnlyRouteNumbersLikeLegacyPresetComponent() {
        assertArrayEquals(
                new String[] {"   Airport"},
                PidsDestinationOptions.getStandardDestinationOptions("  ", "Airport", true, false));
        assertArrayEquals(
                new String[] {"  "},
                PidsDestinationOptions.getStandardDestinationOptions("  ", "", true, false));
    }

    @Test
    void skipsEmbeddingOnlyForTrulyEmptyRouteNumbers() {
        assertArrayEquals(
                new String[] {"Airport"},
                PidsDestinationOptions.getStandardDestinationOptions("", "Airport", true, false));
    }

    @Test
    void leavesDestinationUntouchedWhenRouteBadgeIsShown() {
        assertArrayEquals(
                new String[] {"Airport|Expo".split("\\|", -1)[0], "Airport|Expo".split("\\|", -1)[1]},
                PidsDestinationOptions.getStandardDestinationOptions("AEL|EAL", "Airport|Expo", true, true));
    }
}
