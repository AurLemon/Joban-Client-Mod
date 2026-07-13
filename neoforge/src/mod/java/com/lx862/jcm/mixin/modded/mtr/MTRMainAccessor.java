package com.lx862.jcm.mixin.modded.mtr;

import org.mtr.MTR;
import org.mtr.core.Main;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(value = MTR.class, remap = false)
public interface MTRMainAccessor {
    @Accessor("main")
    static Main getMain() {
        throw new AssertionError();
    }
}
