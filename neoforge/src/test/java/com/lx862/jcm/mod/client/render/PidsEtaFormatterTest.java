package com.lx862.jcm.mod.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class PidsEtaFormatterTest {

    @Test
    void formatsShortEtaLikeLegacyDisplayBehavior() {
        assertEquals("", PidsEtaFormatter.formatShort(0));
        assertEquals("45 sec", PidsEtaFormatter.formatShort(45));
        assertEquals("1 min", PidsEtaFormatter.formatShort(90));
        assertEquals("3 mins", PidsEtaFormatter.formatShort(180));
    }

    @Test
    void formatsEtaAndCarByDestinationLanguageLikeLegacyJsonPresetBehavior() {
        assertEquals("45 秒", PidsEtaFormatter.formatForDestination("機場", 45_000L));
        assertEquals("1 分鐘", PidsEtaFormatter.formatForDestination("機場", 90_000L));
        assertEquals("3 分鐘", PidsEtaFormatter.formatForDestination("機場", 180_000L));
        assertEquals("45 sec", PidsEtaFormatter.formatForDestination("Airport", 45_000L));
        assertEquals("1 min", PidsEtaFormatter.formatForDestination("Airport", 90_000L));
        assertEquals("3 mins", PidsEtaFormatter.formatForDestination("Airport", 180_000L));
        assertEquals("2卡", PidsEtaFormatter.formatCarForDestination("機場", 2));
        assertEquals("1-car", PidsEtaFormatter.formatCarForDestination("Airport", 1));
        assertEquals("4-cars", PidsEtaFormatter.formatCarForDestination("Airport", 4));
    }
}
