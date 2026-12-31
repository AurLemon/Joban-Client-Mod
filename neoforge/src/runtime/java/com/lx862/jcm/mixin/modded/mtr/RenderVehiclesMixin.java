package com.lx862.jcm.mixin.modded.mtr;

import com.lx862.jcm.mod.config.JCMClientConfig;
import com.lx862.mtrscripting.core.primitive.ScriptInstance;
import com.lx862.mtrscripting.core.primitive.UniqueKey;
import com.lx862.mtrscripting.core.util.render.ScriptRenderManager;
import com.lx862.mtrscripting.mod.impl.mtr.vehicle.NTETrainWrapper;
import com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleScriptContext;
import com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleScriptInstance;
import com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleWrapper;
import com.lx862.mtrscripting.mod.resource.MTRContentResourceManager;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.mtrscripting.core.primitive.ParsedScript;
import net.minecraft.world.phys.Vec3;
import org.mtr.core.data.Vehicle;
import org.mtr.core.data.VehicleCar;
import org.mtr.core.tool.Vector;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectImmutableList;
import org.mtr.client.MinecraftClientData;
import org.mtr.data.VehicleExtension;
import org.mtr.client.VehicleRidingMovement;
import org.mtr.render.PositionAndRotation;
import org.mtr.render.RenderVehicles;
import org.mtr.render.StoredMatrixTransformations;
import org.mtr.resource.VehicleResource;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Mixin(value = RenderVehicles.class, remap = false)
public class RenderVehiclesMixin {
    private static final double BOGIE_MATCH_DISTANCE_SQUARED = 4.0E-4;

    @Inject(method = "render(JLnet/minecraft/world/phys/Vec3;)V", at = @At("HEAD"))
    private static void jsblock$executeScript(long millisElapsed, Vec3 cameraShakeOffset, CallbackInfo ci) {
        if (!MTRContentScripting.isReady()) {
            return;
        }
        com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleVisibility.beginFrame();
        for(VehicleExtension vehicle : MinecraftClientData.getInstance().vehicles) {
            ObjectImmutableList<VehicleCar> cars = vehicle.vehicleExtraData.immutableVehicleCars;
            if (cars.isEmpty()) continue;
            Object2ObjectOpenHashMap<String, ParsedScript> scriptsInVehicle = new Object2ObjectOpenHashMap<>();

            for (VehicleCar vehicleCar : cars) {
                String scriptEntryId = MTRContentResourceManager.getVehicleScriptEntryId(vehicleCar.getVehicleId());
                ParsedScript script = MTRContentResourceManager.getVehicleScript(scriptEntryId);
                if (script == null || scriptsInVehicle.containsKey(scriptEntryId)) continue;
                scriptsInVehicle.put(scriptEntryId, script);
            }

            if (scriptsInVehicle.isEmpty()) continue;
            var positions = vehicle.getSmoothedVehicleCarsAndPositions(0);
            if (positions.size() != cars.size() || positions.stream().anyMatch(pair -> pair.right().isEmpty())) continue;
            for(Map.Entry<String, ParsedScript> scriptEntry : scriptsInVehicle.entrySet()) {
                String scriptEntryId = scriptEntry.getKey();
                List<Integer> carsForScripts = new ArrayList<>();
                for(int i = 0; i < cars.size(); i++) {
                    if(MTRContentResourceManager.getVehicleScriptEntryId(cars.get(i).getVehicleId()).equals(scriptEntryId)) carsForScripts.add(i);
                }
                int[] carsArray = carsForScripts.stream().mapToInt(i->i).toArray();
                boolean requireDataPrefetching = MTRContentResourceManager.shouldPrefetchVehicleData(scriptEntryId);

                VehicleScriptInstance scriptInstance = (VehicleScriptInstance) MTRContentScripting.getScriptManager().getInstanceManager().getInstance(new UniqueKey("vehicle", vehicle.getHexId(), scriptEntryId), () -> new VehicleScriptInstance(new VehicleScriptContext(vehicle, scriptEntryId, carsArray, requireDataPrefetching), vehicle, scriptEntry.getValue()));
                if(scriptInstance == null) continue;

                VehicleScriptContext.DataFetchMode dataFetchMode = ((VehicleScriptContext)scriptInstance.getContextObject()).getDataFetchMode();
                VehicleWrapper wrapperObject = new NTETrainWrapper(dataFetchMode, vehicle);
                scriptInstance.setWrapperObject(wrapperObject);
                scriptInstance.beginRenderFrame();

                if(dataFetchMode == VehicleScriptContext.DataFetchMode.MANDATORY && !wrapperObject.isStopsDataFullyFetched()) {
                    continue;
                }

                scriptInstance.getScript().invokeRenderFunctions(scriptInstance, () -> {
                    VehicleScriptContext ctx = (VehicleScriptContext) scriptInstance.getContextObject();
                    scriptInstance.capturedScriptCalls.capture(ctx.getScriptCallsHolder());
                    ctx.resetForNextRun();
                });
            }
        }
    }

    @Inject(
            method = "lambda$render$3(Lnet/minecraft/world/phys/Vec3;Ljava/lang/Double;Lorg/mtr/render/PositionAndRotation;Lnet/minecraft/world/phys/Vec3;Lorg/mtr/resource/VehicleResource;Lorg/mtr/data/VehicleExtension;ZLorg/mtr/render/PositionAndRotation;ILorg/mtr/render/PositionAndRotation;)V",
            at = @At("HEAD"),
            cancellable = true
    )
    private static void jsblock$hideRidingVehicleBogieAndScript(
            Vec3 vec3,
            Double cabinYaw,
            PositionAndRotation previousPositionAndRotation,
            Vec3 cameraShakeOffset,
            VehicleResource vehicleResource,
            VehicleExtension vehicle,
            boolean useAbsolutePosition,
            PositionAndRotation lightProbePositionAndRotation,
            int bogieIndex,
            PositionAndRotation bogiePositionAndRotation,
            CallbackInfo ci
    ) {
        if (JCMClientConfig.INSTANCE.mtrPatch.hideRidingVehicle.value() && VehicleRidingMovement.isRiding(vehicle.getId())) {
            ci.cancel();
        }
    }

    @Inject(
            method = "lambda$render$3(Lnet/minecraft/world/phys/Vec3;Ljava/lang/Double;Lorg/mtr/render/PositionAndRotation;Lnet/minecraft/world/phys/Vec3;Lorg/mtr/resource/VehicleResource;Lorg/mtr/data/VehicleExtension;ZLorg/mtr/render/PositionAndRotation;ILorg/mtr/render/PositionAndRotation;)V",
            at = @At("TAIL")
    )
    private static void jsblock$renderCapturedVehicleBogieScript(
            Vec3 vec3,
            Double cabinYaw,
            PositionAndRotation previousPositionAndRotation,
            Vec3 cameraShakeOffset,
            VehicleResource vehicleResource,
            VehicleExtension vehicle,
            boolean useAbsolutePosition,
            PositionAndRotation lightProbePositionAndRotation,
            int bogieIndex,
            PositionAndRotation bogiePositionAndRotation,
            CallbackInfo ci
    ) {
        if (!MTRContentScripting.isReady()) {
            return;
        }

        MatchedBogie matchedBogie = findMatchedBogie(vehicle, bogiePositionAndRotation, bogieIndex);
        if (matchedBogie == null) {
            return;
        }

        VehicleCar vehicleCar = vehicle.vehicleExtraData.immutableVehicleCars.get(matchedBogie.carIndex());
        String scriptGroupId = MTRContentResourceManager.getVehicleScriptEntryId(vehicleCar.getVehicleId());
        if (scriptGroupId == null) {
            return;
        }

        ScriptInstance<?> scriptInstance = MTRContentScripting.getScriptManager().getInstanceManager().getInstance(new UniqueKey("vehicle", vehicle.getHexId(), scriptGroupId));
        if (!(scriptInstance instanceof VehicleScriptInstance vehicleScriptInstance)) {
            return;
        }

        if (!vehicleScriptInstance.markBogieRendered(matchedBogie.carIndex(), matchedBogie.bogieIndex())) {
            return;
        }

        List<ScriptRenderManager> bogieRenderManagers = vehicleScriptInstance.capturedScriptCalls.carBogieRenderers.get(matchedBogie.carIndex());
        if (bogieRenderManagers == null || matchedBogie.bogieIndex() >= bogieRenderManagers.size()) {
            return;
        }

        ScriptRenderManager bogieRenderManager = bogieRenderManagers.get(matchedBogie.bogieIndex());
        if (bogieRenderManager == null) {
            return;
        }

        PositionAndRotation renderPositionAndRotation = RenderVehicles.getRenderPositionAndRotation(vec3, cabinYaw, previousPositionAndRotation, bogiePositionAndRotation, cameraShakeOffset);
        StoredMatrixTransformations storedMatrixTransformations = RenderVehicles.getStoredMatrixTransformations(vec3 == null, renderPositionAndRotation, 0);
        storedMatrixTransformations.add(poseStack -> org.mtr.tool.Drawing.rotateXDegrees(poseStack, 180));
        bogieRenderManager.invoke(net.minecraft.client.Minecraft.getInstance().level, storedMatrixTransformations, net.minecraft.core.Direction.NORTH, lightProbePositionAndRotation.light);
    }

    private static MatchedBogie findMatchedBogie(VehicleExtension vehicle, PositionAndRotation bogiePositionAndRotation, int expectedBogieIndex) {
        ObjectImmutableList<VehicleCar> cars = vehicle.vehicleExtraData.immutableVehicleCars;
        double bestDistanceSquared = Double.MAX_VALUE;
        MatchedBogie bestMatch = null;

        for (int carIndex = 0; carIndex < cars.size(); carIndex++) {
            List<Vehicle.BogiePosition> bogiePositions = vehicle.getSmoothedVehicleCarsAndPositions(0).get(carIndex).right();
            if (expectedBogieIndex < 0 || expectedBogieIndex >= bogiePositions.size()) {
                continue;
            }

            Vehicle.BogiePosition bogiePosition = bogiePositions.get(expectedBogieIndex);
            Vector position1 = bogiePosition.positionAndTiltAngle1().position();
            Vector position2 = bogiePosition.positionAndTiltAngle2().position();
            double midpointX = (position1.x() + position2.x()) / 2.0;
            double midpointY = (position1.y() + position2.y()) / 2.0;
            double midpointZ = (position1.z() + position2.z()) / 2.0;
            double dx = midpointX - bogiePositionAndRotation.position.x();
            double dy = midpointY - bogiePositionAndRotation.position.y();
            double dz = midpointZ - bogiePositionAndRotation.position.z();
            double distanceSquared = dx * dx + dy * dy + dz * dz;

            if (distanceSquared < bestDistanceSquared) {
                bestDistanceSquared = distanceSquared;
                bestMatch = new MatchedBogie(carIndex, expectedBogieIndex);
            }
        }

        if (bestDistanceSquared > BOGIE_MATCH_DISTANCE_SQUARED) {
            return null;
        }

        return bestMatch;
    }

    private record MatchedBogie(int carIndex, int bogieIndex) {
    }
}
