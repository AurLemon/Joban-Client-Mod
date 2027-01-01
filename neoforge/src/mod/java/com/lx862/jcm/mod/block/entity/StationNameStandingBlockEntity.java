package com.lx862.jcm.mod.block.entity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import org.mtr.block.BlockStationNameTallBase;
import net.minecraft.world.level.block.state.BlockState;

public final class StationNameStandingBlockEntity extends BlockStationNameTallBase.BlockEntityTallBase {
    public StationNameStandingBlockEntity(BlockPos pos, BlockState blockState) {
        super(JCMBlockEntities.STATION_NAME_STANDING.get(), pos, blockState, 0.07F, false);
    }
}
