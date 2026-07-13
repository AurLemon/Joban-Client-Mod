package com.lx862.jcm.mixin.modded.mtrpatch;

import net.minecraft.resources.ResourceLocation;
import org.mtr.resource.CustomResourceTools;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = CustomResourceTools.class, remap = false)
public interface CustomResourceToolsMixin {
    @Inject(method = "formatIdentifierWithDefault", at = @At("HEAD"), cancellable = true)
    private static void jsblock$useExtensionAwareFallback(String resource, String extension, CallbackInfoReturnable<ResourceLocation> cir) {
        ResourceLocation parsed = CustomResourceTools.formatIdentifier(resource, extension);
        if (parsed != null) {
            cir.setReturnValue(parsed);
            return;
        }

        if ("json".equals(extension)) {
            cir.setReturnValue(ResourceLocation.fromNamespaceAndPath("mtr", "models/block/platform_psd.json"));
            return;
        }

        cir.setReturnValue(ResourceLocation.fromNamespaceAndPath("mtr", "textures/block/transparent.png"));
    }
}
