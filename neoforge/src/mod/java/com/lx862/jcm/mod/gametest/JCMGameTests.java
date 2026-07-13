package com.lx862.jcm.mod.gametest;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.RegisterGameTestsEvent;

public final class JCMGameTests {
    private JCMGameTests() {
    }

    @SubscribeEvent
    public static void register(RegisterGameTestsEvent event) {
        event.register(AutoIronDoorGameTests.class);
        event.register(DirectPlacementGameTests.class);
        event.register(InteractionPassThroughGameTests.class);
        event.register(PidsPlacementGameTests.class);
        event.register(SoundLooperGameTests.class);
        event.register(UtilityBlockGameTests.class);
    }
}
