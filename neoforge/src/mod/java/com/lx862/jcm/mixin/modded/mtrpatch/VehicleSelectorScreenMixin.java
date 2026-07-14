package com.lx862.jcm.mixin.modded.mtrpatch;

import net.minecraft.client.gui.screens.Screen;
import org.mtr.client.CustomResourceLoader;
import org.mtr.core.data.Siding;
import org.mtr.core.data.VehicleCar;
import org.mtr.libraries.it.unimi.dsi.fastutil.ints.IntArrayList;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.Object2ObjectOpenHashMap;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.resource.VehicleResource;
import org.mtr.screen.VehicleSelectorScreen;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = VehicleSelectorScreen.class, remap = false)
public abstract class VehicleSelectorScreenMixin {
    @Shadow
    @Final
    private Siding siding;

    @Shadow
    @Final
    private ObjectArrayList<VehicleCar> selectedVehicleCars;

    @Shadow
    private boolean canAddCar(ObjectArrayList<VehicleCar> objectArrayList, VehicleResource vehicleResource) {
        throw new AssertionError();
    }

    @Shadow
    private void updateListWidgets() {
        throw new AssertionError();
    }

    @Inject(method = "lambda$updateListWidgets$13", at = @At("HEAD"), cancellable = true)
    private void jsblock$autofillVehicleFormation(IntArrayList ignoredIndexList, VehicleResource clickedVehicle, CallbackInfo ci) {
        if (!Screen.hasShiftDown()) {
            return;
        }

        FormationResources formation = resolveFormation(clickedVehicle);
        if (formation == null) {
            return;
        }

        ObjectArrayList<VehicleCar> filledFormation = buildFormation(formation);
        if (filledFormation == null) {
            return;
        }

        selectedVehicleCars.clear();
        selectedVehicleCars.addAll(filledFormation);
        updateListWidgets();
        ci.cancel();
    }

    @Unique
    private FormationResources resolveFormation(VehicleResource clickedVehicle) {
        String baseId = clickedVehicle.getId()
                .replace("_trailer", "")
                .replace("_cab_1", "")
                .replace("_cab_2", "")
                .replace("_cab_3", "");

        Object2ObjectOpenHashMap<String, VehicleResource> resourcesById = new Object2ObjectOpenHashMap<>();
        CustomResourceLoader.iterateVehicles(siding.getTransportMode(), resource -> resourcesById.put(resource.getId(), resource));

        VehicleResource headVehicle = resourcesById.get(baseId + "_cab_1");
        VehicleResource trailerVehicle = resourcesById.get(baseId + "_trailer");
        VehicleResource tailVehicle = resourcesById.get(baseId + "_cab_2");
        if (headVehicle == null || trailerVehicle == null || tailVehicle == null) {
            return null;
        }

        double remainingLength = siding.getRailLength() - headVehicle.getLength() - tailVehicle.getLength();
        if (remainingLength < trailerVehicle.getLength()) {
            return null;
        }

        return new FormationResources(headVehicle, trailerVehicle, tailVehicle, remainingLength);
    }

    @Unique
    private ObjectArrayList<VehicleCar> buildFormation(FormationResources formation) {
        ObjectArrayList<VehicleCar> candidate = new ObjectArrayList<>();
        double remainingLength = formation.remainingTrailerLength();

        if (!canAddCar(candidate, formation.headVehicle())) {
            return null;
        }
        candidate.add(toVehicleCar(formation.headVehicle()));

        int trailerCount = 0;
        while (remainingLength >= formation.trailerVehicle().getLength() && canAddCar(candidate, formation.trailerVehicle())) {
            candidate.add(toVehicleCar(formation.trailerVehicle()));
            remainingLength -= formation.trailerVehicle().getLength();
            trailerCount++;
        }

        if (trailerCount == 0) {
            return null;
        }

        while (!canAddCar(candidate, formation.tailVehicle()) && trailerCount > 0) {
            candidate.remove(candidate.size() - 1);
            remainingLength += formation.trailerVehicle().getLength();
            trailerCount--;
        }

        if (trailerCount == 0 || !canAddCar(candidate, formation.tailVehicle())) {
            return null;
        }

        candidate.add(toVehicleCar(formation.tailVehicle()));
        return candidate;
    }

    @Unique
    private static VehicleCar toVehicleCar(VehicleResource vehicleResource) {
        return new VehicleCar(
                vehicleResource.getId(),
                vehicleResource.getLength(),
                vehicleResource.getWidth(),
                vehicleResource.getCapacity(),
                vehicleResource.getBogie1Position(),
                vehicleResource.getBogie2Position(),
                vehicleResource.getCouplingPadding1(),
                vehicleResource.getCouplingPadding2());
    }

    @Unique
    private record FormationResources(
            VehicleResource headVehicle,
            VehicleResource trailerVehicle,
            VehicleResource tailVehicle,
            double remainingTrailerLength) {
    }
}
