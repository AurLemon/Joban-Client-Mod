package com.lx862.jcm.mixin.modded.mtrpatch;

import com.lx862.jcm.mod.Constants;
import net.minecraft.resources.ResourceLocation;
import org.apache.commons.lang3.StringUtils;
import org.mtr.model.ModelLoaderBase;
import org.mtr.model.ObjModelLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = org.mtr.resource.VehicleModel.class, remap = false)
public abstract class VehicleModelMixin {
    private static final Logger LOGGER = LoggerFactory.getLogger(Constants.MOD_NAME + "/MTRDiag");
    private static final String DEFAULT_RAIL_MODEL = "mtr:models/rail/rail.obj";

    @Inject(method = "getModelLoaderBase", at = @At("HEAD"), cancellable = true)
    private static void jsblock$logInvalidModelInputs(
            String modelResource,
            String textureResource,
            org.mtr.resource.ResourceProvider resourceProvider,
            boolean flipTextureV,
            CallbackInfoReturnable<ModelLoaderBase> cir) {
        if (modelResource.isEmpty()) {
            ResourceLocation defaultTexture = org.mtr.resource.CustomResourceTools.formatIdentifierWithDefault(textureResource, "png");
            ResourceLocation defaultModel = ResourceLocation.parse(DEFAULT_RAIL_MODEL);
            ObjModelLoader modelLoader = new ObjModelLoader(defaultTexture);
            modelLoader.loadModel(
                    resourceProvider.get(defaultModel),
                    path -> resourceProvider.get(org.mtr.resource.CustomResourceTools.getResourceFromSamePath(DEFAULT_RAIL_MODEL, path, "mtl")),
                    path -> StringUtils.isEmpty(path)
                            ? defaultTexture
                            : org.mtr.resource.CustomResourceTools.getResourceFromSamePath(DEFAULT_RAIL_MODEL, path, "png"),
                    true,
                    flipTextureV);
            LOGGER.warn(
                    "MTR returned an empty rail model resource; falling back to {} with texture '{}'",
                    DEFAULT_RAIL_MODEL,
                    textureResource);
            cir.setReturnValue(modelLoader);
            return;
        }

        if (!modelResource.endsWith(".bbmodel") && !modelResource.endsWith(".obj")) {
            LOGGER.error(
                    "MTR invalid model input detected: modelResource='{}', textureResource='{}', flipTextureV={}",
                    modelResource,
                    textureResource,
                    flipTextureV);
            LOGGER.error("MTR invalid model stack trace", new IllegalStateException("invalid-model-callsite"));
        }
    }
}
