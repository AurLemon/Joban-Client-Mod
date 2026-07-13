package com.lx862.jcm.mod.blockentity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class SubsidyMachineBlockEntity extends BlockEntity {
    private int subsidyAmount = 10;
    private int cooldown = 0;

    public SubsidyMachineBlockEntity(BlockPos pos, BlockState blockState) {
        super(JCMBlockEntities.SUBSIDY_MACHINE.get(), pos, blockState);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("price_per_click", subsidyAmount);
        tag.putInt("timeout", cooldown);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        subsidyAmount = tag.getInt("price_per_click");
        cooldown = tag.getInt("timeout");
    }

    public int getSubsidyAmount() {
        return subsidyAmount;
    }

    public int getCooldown() {
        return cooldown;
    }

    public void setData(int subsidyAmount, int cooldown) {
        this.subsidyAmount = subsidyAmount;
        this.cooldown = cooldown;
        setChanged();
    }
}
