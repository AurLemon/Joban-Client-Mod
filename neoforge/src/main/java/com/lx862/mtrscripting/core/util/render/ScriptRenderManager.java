package com.lx862.mtrscripting.core.util.render;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.annotation.ValueNullable;
import com.lx862.mtrscripting.core.util.Matrices;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import org.mtr.render.StoredMatrixTransformations;

import java.util.ArrayList;
import java.util.List;

public class ScriptRenderManager {
    private final List<RenderDrawCall<?>> drawCalls;

    @ApiInternal
    public ScriptRenderManager() {
        this.drawCalls = new ArrayList<>();
    }

    @ApiInternal
    protected ScriptRenderManager(List<RenderDrawCall<?>> drawCalls) {
        this.drawCalls = new ArrayList<>();
        this.drawCalls.addAll(drawCalls);
    }

    public void drawModel(Object modelLike, @ValueNullable Matrices matrices) {
        if (modelLike == null) {
            throw new IllegalArgumentException("modelLike cannot be null");
        }
        if (DynamicModelDrawCall.looksLikeDynamicHolder(modelLike)) {
            draw(new DynamicModelDrawCall().modelHolder(modelLike).matrices(matrices));
        } else {
            draw(new ModelDrawCall().modelObject(modelLike).matrices(matrices));
        }
    }

    public void draw(RenderDrawCall<?> drawCall) {
        drawCall.validate();
        this.drawCalls.add(drawCall);
    }

    @Deprecated
    public void queue(RenderDrawCall<?> drawCall) {
        this.draw(drawCall);
    }

    @ApiInternal
    public void invoke(Level world, StoredMatrixTransformations storedMatrixTransformations, Direction facing, int light) {
        List<RenderDrawCall<?>> drawCalls = new ArrayList<>(this.drawCalls);

        for(RenderDrawCall<?> drawCall : drawCalls) {
            drawCall.run(world, storedMatrixTransformations.copy(), facing, light);
        }
    }

    @ApiInternal
    public ScriptRenderManager copy() {
        return new ScriptRenderManager(this.drawCalls);
    }

    @ApiInternal
    public void reset() {
        this.drawCalls.clear();
    }
}
