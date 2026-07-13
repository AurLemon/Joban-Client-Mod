package com.lx862.jcm.mod.block.entity;

import com.lx862.jcm.mod.block.JCMPIDSBlock;
import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class RVPIDSSIL2BlockEntity extends PIDSBlockEntity {
    public RVPIDSSIL2BlockEntity(BlockPos blockPos, BlockState blockState) {
        super(JCMBlockEntities.RV_PIDS_SIL_2.get(), blockPos, blockState);
    }

    @Override
    public String getPIDSType() {
        return "rv_pids_sil_2";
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
        Direction direction = getBlockState().getValue(JCMPIDSBlock.FACING);
        return direction == Direction.NORTH || direction == Direction.EAST;
    }
}
