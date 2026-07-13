package com.lx862.jcm.mod.blockentity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ButterflyLightBlockEntity extends BlockEntity {
    private int startBlinkingSeconds = 10;

    public ButterflyLightBlockEntity(BlockPos pos, BlockState blockState) {
        super(JCMBlockEntities.BUTTERFLY_LIGHT.get(), pos, blockState);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("seconds_to_blink", startBlinkingSeconds);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        startBlinkingSeconds = tag.getInt("seconds_to_blink");
    }

    public int getStartBlinkingSeconds() {
        return startBlinkingSeconds;
    }

    public void setData(int startBlinkingSeconds) {
        this.startBlinkingSeconds = startBlinkingSeconds;
        setChanged();
    }
}
