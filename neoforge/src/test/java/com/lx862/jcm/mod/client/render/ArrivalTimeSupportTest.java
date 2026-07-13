package com.lx862.jcm.mod.client.render;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ArrivalTimeSupportTest {

    @Test
    void subtractsBothMillisOffsetAndCurrentTime() {
        assertEquals(45L, ArrivalTimeSupport.secondsUntil(1_245_000L, 1_000_000L, 200_000L));
        assertEquals(0L, ArrivalTimeSupport.secondsUntil(1_199_000L, 1_000_000L, 200_000L));
    }
}
