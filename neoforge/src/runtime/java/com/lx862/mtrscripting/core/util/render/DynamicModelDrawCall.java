package com.lx862.mtrscripting.core.util.render;

import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.mtr.render.StoredMatrixTransformations;

public class DynamicModelDrawCall extends RenderDrawCall<DynamicModelDrawCall> {
    private Object dynamicModelHolder;

    public static DynamicModelDrawCall create() {
        return new DynamicModelDrawCall();
    }

    public static DynamicModelDrawCall create(String comment) {
        return create();
    }

    public DynamicModelDrawCall modelHolder(Object model) {
        this.dynamicModelHolder = model;
        return this;
    }

    public static boolean looksLikeDynamicHolder(Object model) {
        if (model == null) {
            return false;
        }
        try {
            model.getClass().getMethod("getUploadedModel");
            return true;
        } catch (NoSuchMethodException ignored) {
            return false;
        }
    }

    @Override
    public void run(Level world, StoredMatrixTransformations storedMatrixTransformations, Direction facing, int light) {
        super.run(world, storedMatrixTransformations, facing, light);
        try {
            Object uploadedModel = this.dynamicModelHolder.getClass().getMethod("getUploadedModel").invoke(this.dynamicModelHolder);
            if (uploadedModel != null) {
                uploadedModel.getClass()
                        .getMethod("draw", StoredMatrixTransformations.class, int.class)
                        .invoke(uploadedModel, storedMatrixTransformations, light);
            }
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Dynamic model holder does not expose expected methods", e);
        }
    }

    @Override
    public void validate() {
        if(this.dynamicModelHolder == null) {
            throw new IllegalStateException("The model holder is not specified!");
        }
    }
}
