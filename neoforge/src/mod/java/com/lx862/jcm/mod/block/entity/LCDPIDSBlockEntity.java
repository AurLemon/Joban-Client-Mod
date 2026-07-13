package com.lx862.jcm.mod.block.entity;

import com.lx862.jcm.mod.block.JCMPIDSBlock;
import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;

public class LCDPIDSBlockEntity extends PIDSBlockEntity {
    public LCDPIDSBlockEntity(BlockPos blockPos, BlockState blockState) {
        super(JCMBlockEntities.LCD_PIDS.get(), blockPos, blockState);
    }

    @Override
    public String getPIDSType() {
        return "lcd_pids";
    }

    @Override
    public String getDefaultPresetId() {
        return "lcd_pids";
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
