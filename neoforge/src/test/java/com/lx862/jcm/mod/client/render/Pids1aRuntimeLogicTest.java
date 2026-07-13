package com.lx862.jcm.mod.client.render;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;
import org.mtr.core.data.Route;

class Pids1aRuntimeLogicTest {

    @Test
    void buildsClockwiseDestinationSequenceLikeOriginalScript() {
        assertArrayEquals(
                new String[] {
                        "AEL 順時針經Airport",
                        "EAL Clockwise via Expo"
                },
                Pids1aRuntimeLogic.getDestinationOptions("AEL|EAL", "Route Name", "Airport|Expo", Route.CircularState.CLOCKWISE));
    }

    @Test
    void doesNotFallbackToRouteNameWhenRouteNumberIsBlank() {
        assertArrayEquals(
                new String[] {
                        "順時針經Airport",
                        "Clockwise via Expo"
                },
                Pids1aRuntimeLogic.getDestinationOptions("", "Airport Express", "Airport|Expo", Route.CircularState.CLOCKWISE));
    }

    @Test
    void keepsEmptyDestinationBlankInsteadOfForcingQuestionMark() {
        assertArrayEquals(
                new String[] {"AEL", "EAL"},
                Pids1aRuntimeLogic.getDestinationOptions("AEL|EAL", "Route Name", "", Route.CircularState.NONE));
    }

    @Test
    void ignoresTrailingEmptyCycleSegmentsLikeOriginalScriptCycleString() {
        assertArrayEquals(
                new String[] {"AEL Airport"},
                Pids1aRuntimeLogic.getDestinationOptions("AEL|", "Route Name", "Airport|", Route.CircularState.NONE));
    }

    @Test
    void preservesLegacyWhitespaceInRouteSegments() {
        assertArrayEquals(
                new String[] {"AEL Airport", "EAL  Expo"},
                Pids1aRuntimeLogic.getDestinationOptions(" AEL|EAL ", "Route Name", "Airport|Expo", Route.CircularState.NONE));
    }

    @Test
    void trimsLegacyWhitespaceInDestinationSegmentsLikeBuiltinScript() {
        assertArrayEquals(
                new String[] {"AEL Airport", "EAL Expo"},
                Pids1aRuntimeLogic.getDestinationOptions("AEL|EAL", "Route Name", " Airport|Expo ", Route.CircularState.NONE));
        assertArrayEquals(
                new String[] {"Expo"},
                Pids1aRuntimeLogic.getDestinationOptions("", "Route Name", " Expo ", Route.CircularState.NONE));
    }

    @Test
    void formatsEtaAndCarCyclesLikeOriginalScript() {
        long millisOffset = 1_000_000L;
        long now = 200_000L;
        assertEquals("45 秒|45 sec", Pids1aRuntimeLogic.getEtaCycle(1_245_000L, millisOffset, now));
        assertEquals("3 分鐘|3 mins", Pids1aRuntimeLogic.getEtaCycle(1_380_000L, millisOffset, now));
        assertEquals("1 分鐘|1 min", Pids1aRuntimeLogic.getEtaCycle(1_260_999L, millisOffset, now));
        assertEquals("2 分鐘|2 mins", Pids1aRuntimeLogic.getEtaCycle(1_320_999L, millisOffset, now));
        assertEquals("0卡|0-car", Pids1aRuntimeLogic.getCarCycle(0));
        assertEquals("1卡|1-car", Pids1aRuntimeLogic.getCarCycle(1));
        assertEquals("4卡|4-cars", Pids1aRuntimeLogic.getCarCycle(4));
    }
}
