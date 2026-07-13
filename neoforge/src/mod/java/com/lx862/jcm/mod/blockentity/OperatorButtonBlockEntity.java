package com.lx862.jcm.mod.blockentity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.registry.Items;

public final class OperatorButtonBlockEntity extends BlockEntity {
    private static final net.minecraft.world.item.Item[] ACCEPTED_KEYS = {
            Items.BASIC_DRIVER_KEY.get(),
            Items.GUARD_KEY.get(),
            Items.ADVANCED_DRIVER_KEY.get(),
            Items.CREATIVE_DRIVER_KEY.get()
    };

    private final boolean[] keyRequirements = new boolean[ACCEPTED_KEYS.length];

    public OperatorButtonBlockEntity(BlockPos pos, BlockState blockState) {
        super(JCMBlockEntities.OPERATOR_BUTTON.get(), pos, blockState);
        for (int i = 0; i < keyRequirements.length; i++) {
            keyRequirements[i] = true;
        }
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        for (int i = 0; i < keyRequirements.length; i++) {
            tag.putBoolean("required_key" + i, keyRequirements[i]);
        }
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        for (int i = 0; i < keyRequirements.length; i++) {
            keyRequirements[i] = !tag.contains("required_key" + i) || tag.getBoolean("required_key" + i);
        }
    }

    public boolean canOpen(ItemStack itemStack) {
        for (int i = 0; i < ACCEPTED_KEYS.length; i++) {
            if (itemStack.is(ACCEPTED_KEYS[i])) {
                return keyRequirements[i];
            }
        }
        return false;
    }

    public boolean[] getKeyRequirements() {
        return keyRequirements.clone();
    }

    public void setKeyRequirements(boolean[] keyRequirements) {
        int limit = Math.min(this.keyRequirements.length, keyRequirements.length);
        System.arraycopy(keyRequirements, 0, this.keyRequirements, 0, limit);
        for (int i = limit; i < this.keyRequirements.length; i++) {
            this.keyRequirements[i] = true;
        }
    }
}
