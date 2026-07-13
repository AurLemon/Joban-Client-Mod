package com.lx862.jcm.mod.block.entity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class DepartureTimerBlockEntity extends BlockEntity {
    public DepartureTimerBlockEntity(BlockPos pos, BlockState blockState) {
        super(JCMBlockEntities.DEPARTURE_TIMER.get(), pos, blockState);
    }
}
