package com.lx862.jcm.mixin.modded.mtr;

import com.lx862.jcm.mod.client.JCMClientLifecycle;
import org.mtr.core.data.Data;
import org.mtr.core.data.Lift;
import org.mtr.core.data.TransportMode;
import org.mtr.core.generated.data.LiftSchema;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = Lift.class, remap = false)
public abstract class LiftMixin extends LiftSchema {
    @Shadow @Final private boolean isClientside;

    protected LiftMixin(TransportMode mode, Data data) {
        super(mode, data);
    }

    @Inject(method = "tick(J)V", at = @At("HEAD"))
    private void jsblock$observeArrival(long millisElapsed, CallbackInfo ci) {
        if (isClientside) JCMClientLifecycle.observeLift((Lift) (Object) this, instructions.size());
    }
}
