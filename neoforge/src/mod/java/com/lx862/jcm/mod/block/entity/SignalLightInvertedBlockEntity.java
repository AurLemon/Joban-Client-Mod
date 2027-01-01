package com.lx862.jcm.mod.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.block.BlockSignalBase;

public final class SignalLightInvertedBlockEntity extends BlockSignalBase.BlockEntityBase {
    public SignalLightInvertedBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, false, pos, blockState);
    }

    @Override
    protected void readNbt(CompoundTag tag) {
        // Compat 1 only sampled neighbor power. Keep redstone input enabled for its existing lamps.
        if (tag.contains("powered") && !tag.contains("accept_redstone")) {
            tag = tag.copy();
            tag.putBoolean("accept_redstone", true);
        }
        super.readNbt(tag);
    }

    @Override
    protected void writeNbt(CompoundTag tag) {
        super.writeNbt(tag);
        tag.putBoolean("powered", level != null && getAcceptRedstone() && level.hasNeighborSignal(worldPosition));
    }
}
