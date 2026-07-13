package com.lx862.jcm.mixin.modded.mtr;

import com.lx862.jcm.mod.client.VehicleScriptCatalog;
import org.mtr.data.VehicleExtension;
import org.mtr.render.StoredMatrixTransformations;
import org.mtr.resource.ModelDisplayPart;
import org.mtr.resource.ModelPropertiesPart;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ModelPropertiesPart.class, remap = false)
public class ModelPropertiesPartMixin {
    @Inject(method = "renderDisplay", at = @At("HEAD"), cancellable = true)
    private void jsblock$hideDisplayParts(
            StoredMatrixTransformations storedMatrixTransformations,
            ModelDisplayPart modelDisplayPart,
            VehicleExtension vehicle,
            int carNumber,
            int[] scrollingDisplayIndexTracker,
            boolean fromResourcePackCreator,
            CallbackInfo ci) {
        String vehicleId = vehicle.getVehicleCarsAndPositions().get(carNumber).left().getVehicleId();
        if (VehicleScriptCatalog.shouldHideDisplayParts(vehicleId)) {
            ci.cancel();
        }
    }
}
