package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.block.entity.APGDoorDRLBlockEntity;
import com.lx862.jcm.mod.registry.JCMItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.mtr.block.BlockPSDAPGDoorBase;
import org.mtr.block.IBlock;

public final class APGDoorDRLBlock extends BlockPSDAPGDoorBase {
    public APGDoorDRLBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public Item asItem() {
        return JCMItems.APG_DOOR_DRL.get();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new APGDoorDRLBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int height = IBlock.getStatePropertySafe(state, HALF) == IBlock.DoubleBlockHalf.UPPER ? 2 : 16;
        return IBlock.getVoxelShapeByDirection(0.0, 0.0, 0.0, 16.0, height, 4.0, IBlock.getStatePropertySafe(state, BlockStateProperties.HORIZONTAL_FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof APGDoorDRLBlockEntity apgDoor)) {
            return Shapes.empty();
        }

        if (apgDoor.getDoorValue() == 0.0) {
            int height = IBlock.getStatePropertySafe(state, HALF) == IBlock.DoubleBlockHalf.UPPER ? 9 : 16;
            return IBlock.getVoxelShapeByDirection(0.0, 0.0, 0.0, 16.0, height, 4.0, IBlock.getStatePropertySafe(state, BlockStateProperties.HORIZONTAL_FACING));
        }
        return Shapes.empty();
    }
}
