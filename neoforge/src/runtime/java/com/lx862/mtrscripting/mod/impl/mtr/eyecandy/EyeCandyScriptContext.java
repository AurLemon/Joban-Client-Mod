package com.lx862.mtrscripting.mod.impl.mtr.eyecandy;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.annotation.ValueNullable;
import com.lx862.mtrscripting.core.integration.VoxelShapeWrapper;
import com.lx862.mtrscripting.core.util.Matrices;
import com.lx862.mtrscripting.core.util.ScriptVector3f;
import com.lx862.mtrscripting.core.util.render.ScriptRenderManager;
import com.lx862.mtrscripting.core.util.sound.ScriptSoundManager;
import com.lx862.mtrscripting.mod.impl.mtr.MTRScriptContext;
import com.lx862.mtrscripting.mod.impl.mtr.eyecandy.event.EyecandyEvents;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.shapes.VoxelShape;

@SuppressWarnings("unused")
public class EyeCandyScriptContext extends MTRScriptContext {
    private final EyecandyEvents events;
    private volatile VoxelShapeWrapper outlineShape;
    private volatile VoxelShapeWrapper collisionShape;
    protected final ScriptSoundManager soundManager;
    protected final ScriptRenderManager renderManager;

    @ApiInternal
    public EyeCandyScriptContext(EyecandyBlockEntityWrapper blockEntity) {
        super(blockEntity.getModelId());
        this.events = new EyecandyEvents();
        this.outlineShape = null;
        this.soundManager = new ScriptSoundManager();
        this.renderManager = new ScriptRenderManager();
    }

    @Deprecated
    public ScriptRenderManager renderManager() {
        return getRenderManager();
    }

    @Deprecated
    public ScriptSoundManager soundManager() {
        return getSoundManager();
    }

    public ScriptRenderManager getRenderManager() {
        return renderManager;
    }

    public ScriptSoundManager getSoundManager() {
        return soundManager;
    }

    public EyecandyEvents events() {
        return events;
    }

    @ApiInternal
    public VoxelShape getOutlineShape() {
        return outlineShape == null ? null : outlineShape.impl();
    }

    @ApiInternal
    public VoxelShape getCollisionShape() {
        return collisionShape == null ? null : collisionShape.impl();
    }

    public void setOutlineShape(VoxelShapeWrapper voxelShapeWrapper) {
        outlineShape = voxelShapeWrapper;
    }

    public void setCollisionShape(VoxelShapeWrapper voxelShapeWrapper) {
        if (!voxelShapeWrapper.impl().isEmpty() && voxelShapeWrapper.impl().bounds().maxY > 1.5) {
            throw new IllegalStateException("Collision shape must not be larger than 1.5 blocks (24 unit)!");
        }
        collisionShape = voxelShapeWrapper;
    }

    public void drawModel(Object model, @ValueNullable Matrices matrices) {
        renderManager().drawModel(model, matrices);
    }

    public void playSound(ResourceLocation id, float volume, float pitch) {
        soundManager().playSound(id, ScriptVector3f.ZERO, volume, pitch);
    }

    @Override
    public void resetForNextRun() {
        renderManager.reset();
        soundManager.reset();
    }
}
