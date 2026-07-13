package com.lx862.jcm.mod.block.entity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.block.BlockPSDTop;

public final class APGGlassDRLBlockEntity extends BlockPSDTop.BlockEntityBase {
    public APGGlassDRLBlockEntity(BlockPos pos, BlockState state) {
        super(JCMBlockEntities.APG_GLASS_DRL.get(), pos, state);
    }
}
