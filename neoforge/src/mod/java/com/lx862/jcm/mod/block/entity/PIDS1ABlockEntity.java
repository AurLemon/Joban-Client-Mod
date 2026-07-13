package com.lx862.jcm.mod.block.entity;

import com.lx862.jcm.mod.block.JCMPIDSBlock;
import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class PIDS1ABlockEntity extends PIDSBlockEntity {
    public PIDS1ABlockEntity(BlockPos blockPos, BlockState blockState) {
        super(JCMBlockEntities.PIDS_1A.get(), blockPos, blockState);
    }

    @Override
    public String getPIDSType() {
        return "pids_1a";
    }

    @Override
    public String getDefaultPresetId() {
        return "pids_1a";
    }

    @Override
    public int getRowAmount() {
        return 3;
    }

    @Override
    public boolean isKeyBlock() {
        Direction direction = getBlockState().getValue(JCMPIDSBlock.FACING);
        return direction == Direction.NORTH || direction == Direction.EAST;
    }
}
