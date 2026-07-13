package com.lx862.jcm.mod.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PidsEtaCycleFormatterTest {

    @Test
    void keepsSingleEtaWhenCarLengthsMatch() {
        assertEquals("45 sec", PidsEtaCycleFormatter.getEtaDisplay("Airport", 45_000L, 8, false, 0));
    }

    @Test
    void cyclesBetweenEtaAndCarUsingDestinationLanguageWhenCarLengthsDiffer() {
        assertEquals("45 秒", PidsEtaCycleFormatter.getEtaDisplay("機場", 45_000L, 8, true, 0));
        assertEquals("8卡", PidsEtaCycleFormatter.getEtaDisplay("機場", 45_000L, 8, true, 80));
        assertEquals("45 sec", PidsEtaCycleFormatter.getEtaDisplay("Airport", 45_000L, 8, true, 0));
        assertEquals("8-cars", PidsEtaCycleFormatter.getEtaDisplay("Airport", 45_000L, 8, true, 80));
    }

    @Test
    void keepsCyclingZeroCarLabelsWhenMixedCarLengthIsEnabledLikeLegacyScript() {
        assertEquals("45 sec", PidsEtaCycleFormatter.getEtaDisplay("Airport", 45_000L, 0, true, 0));
        assertEquals("0-car", PidsEtaCycleFormatter.getEtaDisplay("Airport", 45_000L, 0, true, 80));
        assertEquals("45 秒", PidsEtaCycleFormatter.getEtaDisplay("機場", 45_000L, 0, true, 0));
        assertEquals("0卡", PidsEtaCycleFormatter.getEtaDisplay("機場", 45_000L, 0, true, 80));
    }

    @Test
    void keepsLegacyMinuteBoundariesOnMillisecondEdges() {
        assertEquals("1 min", PidsEtaCycleFormatter.getEtaDisplay("Airport", 60_999L, 0, false, 0));
        assertEquals("2 mins", PidsEtaCycleFormatter.getEtaDisplay("Airport", 120_999L, 0, false, 0));
        assertEquals("1 分鐘", PidsEtaCycleFormatter.getEtaDisplay("機場", 60_999L, 0, false, 0));
        assertEquals("2 分鐘", PidsEtaCycleFormatter.getEtaDisplay("機場", 120_999L, 0, false, 0));
    }

    @Test
    void treatsFullWidthPunctuationDisplaysAsCjkLikeLegacyMtrGui() {
        assertEquals("45 秒", PidsEtaCycleFormatter.getEtaDisplay("「Airport」", 45_000L, 0, false, 0));
        assertEquals("8卡", PidsEtaCycleFormatter.getEtaDisplay("「Airport」", 45_000L, 8, true, 80));
    }
}
