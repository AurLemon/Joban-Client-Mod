package com.lx862.jcm.mixin.modded.mtr;

import com.lx862.mtrscripting.core.util.TimingJS;
import net.minecraft.client.Minecraft;
import org.mtr.render.MainRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = MainRenderer.class, remap = false)
public class MainRendererMixin {
    @Inject(method = "getMillisElapsed", at = @At("RETURN"))
    private static void jsblock$incrementTimer(CallbackInfoReturnable<Long> cir) {
        long elapsedTime = cir.getReturnValue();
        if (elapsedTime > 0) {
            TimingJS.update(Minecraft.getInstance().isPaused() ? 0 : elapsedTime);
        }
    }
}
