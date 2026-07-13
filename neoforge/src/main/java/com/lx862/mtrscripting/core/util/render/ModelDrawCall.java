package com.lx862.mtrscripting.core.util.render;

import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.mtr.render.StoredMatrixTransformations;

public class ModelDrawCall extends RenderDrawCall<ModelDrawCall> {
    private Object model;

    public static ModelDrawCall create() {
        return new ModelDrawCall();
    }

    public static ModelDrawCall create(String comment) {
        return create();
    }

    public ModelDrawCall modelObject(Object model) {
        this.model = model;
        return this;
    }

    @Override
    public void run(Level world, StoredMatrixTransformations storedMatrixTransformations, Direction facing, int light) {
        super.run(world, storedMatrixTransformations, facing, light);
        try {
            this.model.getClass()
                    .getMethod("draw", StoredMatrixTransformations.class, int.class)
                    .invoke(this.model, storedMatrixTransformations, light);
        } catch (ReflectiveOperationException e) {
            throw new IllegalStateException("Model object does not expose draw(StoredMatrixTransformations, int)", e);
        }
    }

    @Override
    public void validate() {
        if(this.model == null) {
            throw new IllegalStateException("The model object is not specified!");
        }
    }
}
