package com.lx862.jcm.mod.block.entity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;

public final class PIDSProjectorBlockEntity extends PIDSBlockEntity {
    private double offsetX;
    private double offsetY;
    private double offsetZ;
    private double rotateX;
    private double rotateY;
    private double rotateZ;
    private double scale = 1.0D;

    public PIDSProjectorBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(JCMBlockEntities.PIDS_PROJECTOR.get(), blockPos, blockState);
    }

    @Override
    protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider registries) {
        super.loadAdditional(compoundTag, registries);
        offsetX = compoundTag.getDouble("x1");
        offsetY = compoundTag.getDouble("y1");
        offsetZ = compoundTag.getDouble("z1");
        rotateX = compoundTag.getDouble("rotateX");
        rotateY = compoundTag.getDouble("rotateY");
        rotateZ = compoundTag.getDouble("rotateZ");
        scale = compoundTag.contains("scale") ? compoundTag.getDouble("scale") : 1.0D;
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider registries) {
        super.saveAdditional(compoundTag, registries);
        compoundTag.putDouble("x1", offsetX);
        compoundTag.putDouble("y1", offsetY);
        compoundTag.putDouble("z1", offsetZ);
        compoundTag.putDouble("rotateX", rotateX);
        compoundTag.putDouble("rotateY", rotateY);
        compoundTag.putDouble("rotateZ", rotateZ);
        compoundTag.putDouble("scale", scale);
    }

    @Override
    public String getPIDSType() {
        return "pids_projector";
    }

    @Override
    public String getDefaultPresetId() {
        return "rv_pids";
    }

    @Override
    public int getRowAmount() {
        return 4;
    }

    @Override
    public boolean isKeyBlock() {
        return true;
    }

    public void setProjectorData(
            String[] customMessages,
            LongAVLTreeSet platformIds,
            boolean[] rowHidden,
            boolean hidePlatformNumber,
            String presetId,
            double offsetX,
            double offsetY,
            double offsetZ,
            double rotateX,
            double rotateY,
            double rotateZ,
            double scale) {
        super.setData(customMessages, platformIds, rowHidden, hidePlatformNumber, presetId);
        this.offsetX = offsetX;
        this.offsetY = offsetY;
        this.offsetZ = offsetZ;
        this.rotateX = rotateX;
        this.rotateY = rotateY;
        this.rotateZ = rotateZ;
        this.scale = scale <= 0.0D ? 1.0D : scale;
        setChanged();
    }

    public double getOffsetX() {
        return offsetX;
    }

    public double getOffsetY() {
        return offsetY;
    }

    public double getOffsetZ() {
        return offsetZ;
    }

    public double getRotateX() {
        return rotateX;
    }

    public double getRotateY() {
        return rotateY;
    }

    public double getRotateZ() {
        return rotateZ;
    }

    public double getScale() {
        return scale <= 0.0D ? 1.0D : scale;
    }
}
