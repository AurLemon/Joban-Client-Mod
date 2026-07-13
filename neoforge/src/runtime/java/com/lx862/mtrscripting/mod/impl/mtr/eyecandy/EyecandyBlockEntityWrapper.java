package com.lx862.mtrscripting.mod.impl.mtr.eyecandy;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.util.ScriptVector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import org.mtr.block.BlockEyeCandy;
import org.mtr.block.IBlock;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

public class EyecandyBlockEntityWrapper {
    private final BlockEyeCandy.EyeCandyBlockEntity blockEntity;

    @Deprecated
    public final String prefabId;
    @Deprecated
    public final float translateX;
    @Deprecated
    public final float translateY;
    @Deprecated
    public final float translateZ;
    @Deprecated
    public final float rotateX;
    @Deprecated
    public final float rotateY;
    @Deprecated
    public final float rotateZ;
    @Deprecated
    public final boolean fullLight;

    public EyecandyBlockEntityWrapper(BlockEyeCandy.EyeCandyBlockEntity blockEntity) {
        this.blockEntity = blockEntity;
        this.prefabId = blockEntity.getModelId();
        this.translateX = blockEntity.getTranslateX();
        this.translateY = blockEntity.getTranslateY();
        this.translateZ = blockEntity.getTranslateZ();
        this.rotateX = blockEntity.getRotateX();
        this.rotateY = blockEntity.getRotateY();
        this.rotateZ = blockEntity.getRotateZ();
        this.fullLight = blockEntity.isFullBrightness();
    }

    public String getModelId() {
        return prefabId;
    }

    public float getTranslateX() {
        return translateX;
    }

    public float getTranslateY() {
        return translateY;
    }

    public float getTranslateZ() {
        return translateZ;
    }

    public float getRotateX() {
        return rotateX;
    }

    public float getRotateY() {
        return rotateY;
    }

    public float getRotateZ() {
        return rotateZ;
    }

    public boolean getFullBrightness() {
        return fullLight;
    }

    public ScriptVector3f pos() {
        return new ScriptVector3f(blockEntity.getBlockPos()).add(getTranslateX(), getTranslateY(), getTranslateZ());
    }

    public ScriptVector3f blockPos() {
        return new ScriptVector3f(blockEntity.getBlockPos());
    }

    public Direction facing() {
        return IBlock.getStatePropertySafe(blockEntity.getBlockState(), HORIZONTAL_FACING);
    }

    public boolean isCrosshairTarget() {
        HitResult hitResult = Minecraft.getInstance().hitResult;
        return hitResult instanceof BlockHitResult blockHitResult && blockHitResult.getBlockPos().equals(blockEntity.getBlockPos());
    }

    @Deprecated
    public BlockPos getWorldPos() {
        return blockPos().rawBlockPos();
    }

    @Deprecated
    public ScriptVector3f getWorldPosVector3f() {
        return blockPos();
    }

    @Deprecated
    public ScriptVector3f getTransformPosVector3f() {
        return pos();
    }

    public int redstoneLevel() {
        return blockEntity.getLevel() == null ? 0 : blockEntity.getLevel().getBestNeighborSignal(blockEntity.getBlockPos());
    }

    @ApiInternal
    public boolean removed() {
        return blockEntity.isRemoved()
                || blockEntity.getLevel() == null
                || blockEntity.getLevel().getBlockEntity(blockEntity.getBlockPos()) != blockEntity;
    }
}
