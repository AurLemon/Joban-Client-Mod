package com.lx862.jcm.mixin.modded.mtr;

import com.lx862.jcm.mod.config.JCMClientConfig;
import com.lx862.mtrscripting.core.primitive.ScriptInstance;
import com.lx862.mtrscripting.core.primitive.UniqueKey;
import com.lx862.mtrscripting.core.util.ScriptVector3f;
import com.lx862.mtrscripting.core.util.render.ScriptRenderManager;
import com.lx862.mtrscripting.core.util.sound.ScriptSoundManager;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleScriptInstance;
import com.lx862.mtrscripting.mod.resource.MTRContentResourceManager;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import org.mtr.core.data.Vehicle;
import org.mtr.core.data.VehicleCar;
import org.mtr.core.tool.Vector;
import org.mtr.data.VehicleExtension;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.model.BuiltVehicleModelHolder;
import org.mtr.client.VehicleRidingMovement;
import org.mtr.render.StoredMatrixTransformations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = BuiltVehicleModelHolder.class, remap = false)
public class BuiltVehicleModelHolderMixin {
    @Inject(method = "render(Lorg/mtr/render/StoredMatrixTransformations;Lorg/mtr/data/VehicleExtension;IZ[IILorg/mtr/libraries/it/unimi/dsi/fastutil/objects/ObjectArrayList;Z)V", at = @At("HEAD"), cancellable = true)
    private void jsblock$hideRidingVehicleRender(
            StoredMatrixTransformations storedMatrixTransformations,
            VehicleExtension vehicle,
            int carNumber,
            boolean renderDisplays,
            int[] scrollingDisplayIndexTracker,
            int light,
            ObjectArrayList<?> doorways,
            boolean noOpenDoorways,
            CallbackInfo ci
    ) {
        if (JCMClientConfig.INSTANCE.mtrPatch.hideRidingVehicle.value() && VehicleRidingMovement.isRiding(vehicle.getId())) {
            ci.cancel();
        }
    }

    @Inject(method = "render(Lorg/mtr/render/StoredMatrixTransformations;Lorg/mtr/data/VehicleExtension;IZ[IILorg/mtr/libraries/it/unimi/dsi/fastutil/objects/ObjectArrayList;Z)V", at = @At("TAIL"))
    private void jsblock$renderCapturedVehicleScript(
            StoredMatrixTransformations storedMatrixTransformations,
            VehicleExtension vehicle,
            int carNumber,
            boolean renderDisplays,
            int[] scrollingDisplayIndexTracker,
            int light,
            ObjectArrayList<?> doorways,
            boolean noOpenDoorways,
            CallbackInfo ci
    ) {
        if (!MTRContentScripting.isReady()) {
            return;
        }

        if (Minecraft.getInstance().level == null) {
            return;
        }

        if (carNumber < 0 || carNumber >= vehicle.vehicleExtraData.immutableVehicleCars.size()) return;
        com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleVisibility.mark(vehicle.getId(), carNumber);
        VehicleCar vehicleCar = vehicle.vehicleExtraData.immutableVehicleCars.get(carNumber);
        String scriptGroupId = MTRContentResourceManager.getVehicleScriptEntryId(vehicleCar.getVehicleId());
        if (scriptGroupId == null) {
            return;
        }

        ScriptInstance<?> scriptInstance = MTRContentScripting.getScriptManager().getInstanceManager().getInstance(new UniqueKey("vehicle", vehicle.getHexId(), scriptGroupId));
        if (!(scriptInstance instanceof VehicleScriptInstance vehicleScriptInstance)) {
            return;
        }

        if (!vehicleScriptInstance.markCarRendered(carNumber)) {
            return;
        }

        ScriptRenderManager carRenderManager = vehicleScriptInstance.capturedScriptCalls.carRenderManagers.get(carNumber);
        ScriptSoundManager carSoundManager = vehicleScriptInstance.capturedScriptCalls.carSoundManagers.get(carNumber);

        Level world = Minecraft.getInstance().level;
        if (carRenderManager != null) {
            StoredMatrixTransformations translatedTransform = storedMatrixTransformations.copy();
            translatedTransform.add(poseStack -> poseStack.translate(0, -1, 0));
            carRenderManager.invoke(world, translatedTransform, net.minecraft.core.Direction.NORTH, light);
        }

        if (carSoundManager != null) {
            ScriptVector3f soundBasePos = getBogieMidpoint(vehicle, carNumber);
            if (soundBasePos != null) {
                carSoundManager.invoke(world, soundBasePos);
            }
            else carSoundManager.reset();
        }
    }

    private static ScriptVector3f getBogieMidpoint(VehicleExtension vehicle, int carNumber) {
        double x = 0;
        double y = 0;
        double z = 0;
        int total = 0;

        var cars = vehicle.getSmoothedVehicleCarsAndPositions(0);
        if (carNumber < 0 || carNumber >= cars.size()) return null;
        ObjectArrayList<Vehicle.BogiePosition> bogiePoses = cars.get(carNumber).right();
        for (Vehicle.BogiePosition bogiePos : bogiePoses) {
            Vector position1 = bogiePos.positionAndTiltAngle1().position();
            Vector position2 = bogiePos.positionAndTiltAngle2().position();
            x += position1.x();
            y += position1.y();
            z += position1.z();
            x += position2.x();
            y += position2.y();
            z += position2.z();
            total += 2;
        }

        if (total == 0) {
            return null;
        }

        return new ScriptVector3f((float) (x / total), (float) (y / total), (float) (z / total));
    }
}
