package com.lx862.jcm.mod.block.entity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.block.BlockPSDAPGDoorBase;

public final class APGDoorDRLBlockEntity extends BlockPSDAPGDoorBase.BlockEntityBase {
    public APGDoorDRLBlockEntity(BlockPos pos, BlockState state) {
        super(JCMBlockEntities.APG_DOOR_DRL.get(), pos, state);
    }
}
