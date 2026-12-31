package com.lx862.jcm.mixin.modded.mtr;

import com.lx862.jcm.mod.scripting.vehicle.VehicleDataCache;
import org.mtr.core.data.Vehicle;
import org.mtr.data.VehicleExtension;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VehicleExtension.class, remap = false)
public class VehicleExtensionMixin {
    @Inject(method = "dispose", at = @At("HEAD"))
    private void jsblock$clearScriptedVehicleStopsCache(CallbackInfo ci) {
        long id = ((Vehicle) (Object) this).getId();
        VehicleDataCache.clearStopsDataCache(id);
        com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache.clearStopsDataCache(id);
    }
}
