package com.lx862.jcm.mixin.modded.mtr;

import com.lx862.jcm.mod.client.render.RailOcclusion;
import com.lx862.jcm.mod.config.JCMClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.Locale;
import java.util.function.Consumer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.mtr.core.data.Rail;
import org.mtr.core.data.RailMath;
import org.mtr.render.RenderRails;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderRails.class, remap = false)
abstract class RenderRailsMixin {
    @Unique private static double jcmGradient = Double.NaN;

    @Shadow
    private static int renderRailStat(PoseStack poses, MultiBufferSource buffers, String key, String value, int row) {
        throw new AssertionError();
    }

    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private static void jcmDisableRails(CallbackInfo callback) {
        jcmGradient = Double.NaN;
        if (JCMClientConfig.INSTANCE.mtrPatch.disableRailRendering.value()) callback.cancel();
    }

    // beta.2 removed the rail worker queue. Wrap only the final list after MTR's distance filter.
    @ModifyArg(method = "render(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/world/phys/Vec3;)V",
            at = @At(value = "INVOKE", target = "Lorg/mtr/libraries/it/unimi/dsi/fastutil/objects/ObjectArrayList;forEach(Ljava/util/function/Consumer;)V", ordinal = 0),
            index = 0, require = 0)
    private static Consumer<Rail> jsblock$filterRails(Consumer<Rail> original) {
        return JCMClientConfig.INSTANCE.mtrPatch.railCullingImprovement.value() ? RailOcclusion.filter(original) : original;
    }

    // beta.2 obtains the preview length once and draws the same stats at both endpoints.
    @Redirect(method = "render", at = @At(value = "INVOKE", target = "Lorg/mtr/core/data/RailMath;getLength()D"))
    private static double jcmMeasureGradient(RailMath rail) {
        double length = rail.getLength();
        jcmGradient = Double.NaN;
        if (Double.isFinite(length) && length > 0) {
            double span = Math.min(length, 1);
            double from = rail.getPosition((length - span) / 2, false).y();
            double to = rail.getPosition((length + span) / 2, false).y();
            jcmGradient = Math.abs(to - from) * 1000 / span;
        }
        return length;
    }

    @Redirect(method = "renderRailStats", at = @At(value = "INVOKE", ordinal = 2,
            target = "Lorg/mtr/render/RenderRails;renderRailStat(Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Ljava/lang/String;Ljava/lang/String;I)I"))
    private static int jcmAppendGradient(PoseStack poses, MultiBufferSource buffers, String key, String value, int row) {
        int next = renderRailStat(poses, buffers, key, value, row);
        if (!Double.isFinite(jcmGradient)) return next;
        String label = net.minecraft.network.chat.Component.translatable("gui.jsblock.map.gradient").getString();
        return renderRailStat(poses, buffers, label, String.format(Locale.ROOT, "%.1f‰", jcmGradient), next);
    }
}
