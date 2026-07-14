package com.lx862.jcm.mod.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.BooleanOp;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.mtr.block.BlockGlassFence;

public final class ThalesTicketBarrierBareBlock extends HorizontalDirectionalBlock {
    private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final IntegerProperty TYPE = IntegerProperty.create("type", 0, 10);
    private static final BooleanProperty FLIPPED = BooleanProperty.create("flipped");

    public ThalesTicketBarrierBareBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(TYPE, 0)
                .setValue(FLIPPED, false));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(ThalesTicketBarrierBareBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, TYPE, FLIPPED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(TYPE, 0)
                .setValue(FLIPPED, false);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(FACING, rotation.rotate(state.getValue(FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(FACING)));
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return makeShape(state, false);
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return makeShape(state, true);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        return getFenceState(neighborState, direction, state, level, pos);
    }

    private static VoxelShape makeShape(BlockState state, boolean collision) {
        Direction facing = state.getValue(FACING);
        boolean hasFence = state.getValue(TYPE) != 0;
        boolean flipped = state.getValue(FLIPPED);
        VoxelShape barrier = orientedBox(12, 0, 0, 16, collision ? 24 : 16, 16, facing);
        if (!hasFence) {
            return barrier;
        }

        VoxelShape fence = flipped
                ? orientedBox(0, 0, 13, 12, collision ? 24 : 19, 16, facing)
                : orientedBox(0, 0, 0, 12, collision ? 24 : 19, 3, facing);
        return Shapes.join(barrier, fence, BooleanOp.OR);
    }

    private static VoxelShape orientedBox(double minX, double minY, double minZ, double maxX, double maxY, double maxZ, Direction facing) {
        return switch (facing) {
            case EAST -> Shapes.box(minZ / 16D, minY / 16D, (16D - maxX) / 16D, maxZ / 16D, maxY / 16D, (16D - minX) / 16D);
            case SOUTH -> Shapes.box((16D - maxX) / 16D, minY / 16D, (16D - maxZ) / 16D, (16D - minX) / 16D, maxY / 16D, (16D - minZ) / 16D);
            case WEST -> Shapes.box((16D - maxZ) / 16D, minY / 16D, minX / 16D, (16D - minZ) / 16D, maxY / 16D, maxX / 16D);
            case NORTH, UP, DOWN -> Shapes.box(minX / 16D, minY / 16D, minZ / 16D, maxX / 16D, maxY / 16D, maxZ / 16D);
        };
    }

    private static BlockState getFenceState(BlockState nearbyState, Direction direction, BlockState state, LevelAccessor level, BlockPos pos) {
        if (nearbyState.getBlock() instanceof ThalesTicketBarrier || nearbyState.getBlock() instanceof ThalesTicketBarrierBareBlock) {
            return state;
        }

        Direction facing = state.getValue(FACING);
        if (nearbyState.getBlock() instanceof BlockGlassFence) {
            Direction nearbyFacing = nearbyState.getValue(FACING);
            boolean valid = nearbyFacing == facing || nearbyFacing == facing.getOpposite();
            boolean flipped = nearbyFacing != facing;
            if (direction != facing.getClockWise() && direction != facing.getCounterClockWise()) {
                valid = false;
            }

            if (valid) {
                int type = getFenceType(nearbyState);
                if (type != 0) {
                    return state.setValue(TYPE, type).setValue(FLIPPED, flipped);
                }
            }
        }

        BlockPos nextToFencePos = pos.relative(facing.getCounterClockWise());
        if (!level.getBlockState(nextToFencePos).isAir()) {
            return state;
        }

        return state.setValue(TYPE, 0);
    }

    private static int getFenceType(BlockState state) {
        if (state.is(org.mtr.registry.Blocks.GLASS_FENCE_CIO.get())) return 1;
        if (state.is(org.mtr.registry.Blocks.GLASS_FENCE_CKT.get())) return 2;
        if (state.is(org.mtr.registry.Blocks.GLASS_FENCE_HEO.get())) return 3;
        if (state.is(org.mtr.registry.Blocks.GLASS_FENCE_MOS.get())) return 4;
        if (state.is(org.mtr.registry.Blocks.GLASS_FENCE_PLAIN.get())) return 5;
        if (state.is(org.mtr.registry.Blocks.GLASS_FENCE_SHM.get())) return 6;
        if (state.is(org.mtr.registry.Blocks.GLASS_FENCE_STAINED.get())) return 7;
        if (state.is(org.mtr.registry.Blocks.GLASS_FENCE_STW.get())) return 8;
        if (state.is(org.mtr.registry.Blocks.GLASS_FENCE_TSH.get())) return 9;
        if (state.is(org.mtr.registry.Blocks.GLASS_FENCE_WKS.get())) return 10;
        return 0;
    }
}
