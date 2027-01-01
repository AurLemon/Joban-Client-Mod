package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.block.entity.APGGlassDRLBlockEntity;
import com.lx862.jcm.mod.registry.JCMItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.mtr.block.BlockAPGGlass;
import org.mtr.block.IBlock;

public final class APGGlassDRLBlock extends BlockAPGGlass {
    public APGGlassDRLBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    static boolean hasMatchingOwner(Level level, BlockPos pos, BlockState state) {
        if (state.getValue(HALF) == IBlock.DoubleBlockHalf.LOWER) return true;
        BlockState lower = level.getBlockState(pos.below());
        return lower.is(state.getBlock()) && lower.getValue(HALF) == IBlock.DoubleBlockHalf.LOWER
                && lower.getValue(BlockStateProperties.HORIZONTAL_FACING) == state.getValue(BlockStateProperties.HORIZONTAL_FACING);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (player.isCreative() && !level.isClientSide() && !APGGlassDRLBlock.hasMatchingOwner(level, pos, state)) {
            return state;
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    public Item asItem() {
        return JCMItems.APG_GLASS_DRL.get();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new APGGlassDRLBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int height = IBlock.getStatePropertySafe(state, HALF) == IBlock.DoubleBlockHalf.UPPER ? 2 : 16;
        return IBlock.getVoxelShapeByDirection(0.0, 0.0, 0.0, 16.0, height, 4.0, IBlock.getStatePropertySafe(state, BlockStateProperties.HORIZONTAL_FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int height = IBlock.getStatePropertySafe(state, HALF) == IBlock.DoubleBlockHalf.UPPER ? 9 : 16;
        return IBlock.getVoxelShapeByDirection(0.0, 0.0, 0.0, 16.0, height, 4.0, IBlock.getStatePropertySafe(state, BlockStateProperties.HORIZONTAL_FACING));
    }
}
