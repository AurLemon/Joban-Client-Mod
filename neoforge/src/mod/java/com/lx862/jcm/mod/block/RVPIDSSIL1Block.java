package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.block.entity.RVPIDSSIL1BlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.mtr.block.IBlock;

public class RVPIDSSIL1Block extends JCMPIDSBlock {
    public RVPIDSSIL1Block(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(RVPIDSSIL1Block::new);
    }

    @Override
    protected VoxelShape getShapeByDirection(Direction facing) {
        VoxelShape vx1 = IBlock.getVoxelShapeByDirection(0, -2, 0, 16, 9, 16, facing);
        VoxelShape vx2 = IBlock.getVoxelShapeByDirection(7.5, 9, 8.5, 8.5, 16, 9.5, facing);
        return Shapes.or(vx1, vx2);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos blockPos, BlockState blockState) {
        return new RVPIDSSIL1BlockEntity(blockPos, blockState);
    }
}
