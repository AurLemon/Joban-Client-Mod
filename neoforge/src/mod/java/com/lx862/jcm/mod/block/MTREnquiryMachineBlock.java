package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.block.behavior.EnquiryMachineBehavior;
import com.lx862.jcm.mod.data.EnquiryScreenType;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class MTREnquiryMachineBlock extends HorizontalDirectionalBlock implements EnquiryMachineBehavior {
    private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final EnumProperty<DoubleBlockHalf> HALF = BlockStateProperties.DOUBLE_BLOCK_HALF;
    private static final VoxelShape LOWER_NORTH_SHAPE = Shapes.box(4 / 16D, 0, 4.5 / 16D, 12 / 16D, 15 / 16D, 11.5 / 16D);
    private static final VoxelShape UPPER_NORTH_BASE = Shapes.box(4 / 16D, 0, 4.5 / 16D, 12 / 16D, 5.6 / 16D, 11.5 / 16D);
    private static final VoxelShape UPPER_NORTH_BAR = Shapes.box(4 / 16D, 5.6569 / 16D, 5.85 / 16D, 12 / 16D, 10.1519 / 16D, 5.95 / 16D);

    public MTREnquiryMachineBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(HALF, DoubleBlockHalf.LOWER));
    }

    @Override
    protected MapCodec<? extends HorizontalDirectionalBlock> codec() {
        return simpleCodec(MTREnquiryMachineBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, HALF);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (pos.getY() >= level.getMaxBuildHeight() - 1 || !level.getBlockState(pos.above()).canBeReplaced(context)) {
            return null;
        }
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(HALF, DoubleBlockHalf.LOWER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (!level.isClientSide()) {
            level.setBlock(pos.above(), state.setValue(HALF, DoubleBlockHalf.UPPER), Block.UPDATE_ALL);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        if (!level.isClientSide()) {
            BlockPos otherPos = state.getValue(HALF) == DoubleBlockHalf.LOWER ? pos.above() : pos.below();
            BlockState otherState = level.getBlockState(otherPos);
            if (otherState.is(this)) {
                level.destroyBlock(otherPos, false);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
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
        boolean upper = state.getValue(HALF) == DoubleBlockHalf.UPPER;
        return switch (state.getValue(FACING)) {
            case EAST -> upper
                    ? Shapes.or(
                            Shapes.box(4.5 / 16D, 0, 4 / 16D, 11.5 / 16D, 5.6 / 16D, 12 / 16D),
                            Shapes.box(10.05 / 16D, 5.6569 / 16D, 4 / 16D, 10.15 / 16D, 10.1519 / 16D, 12 / 16D))
                    : Shapes.box(4.5 / 16D, 0, 4 / 16D, 11.5 / 16D, 15 / 16D, 12 / 16D);
            case SOUTH -> upper
                    ? Shapes.or(
                            Shapes.box(4 / 16D, 0, 4.5 / 16D, 12 / 16D, 5.6 / 16D, 11.5 / 16D),
                            Shapes.box(4 / 16D, 5.6569 / 16D, 10.05 / 16D, 12 / 16D, 10.1519 / 16D, 10.15 / 16D))
                    : Shapes.box(4 / 16D, 0, 4.5 / 16D, 12 / 16D, 15 / 16D, 11.5 / 16D);
            case WEST -> upper
                    ? Shapes.or(
                            Shapes.box(4.5 / 16D, 0, 4 / 16D, 11.5 / 16D, 5.6 / 16D, 12 / 16D),
                            Shapes.box(5.85 / 16D, 5.6569 / 16D, 4 / 16D, 5.95 / 16D, 10.1519 / 16D, 12 / 16D))
                    : Shapes.box(4.5 / 16D, 0, 4 / 16D, 11.5 / 16D, 15 / 16D, 12 / 16D);
            case NORTH, UP, DOWN -> upper ? Shapes.or(UPPER_NORTH_BASE, UPPER_NORTH_BAR) : LOWER_NORTH_SHAPE;
        };
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return state.getValue(HALF) == DoubleBlockHalf.LOWER
                ? level.getBlockState(pos.above()).canBeReplaced()
                : level.getBlockState(pos.below()).is(this);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        DoubleBlockHalf half = state.getValue(HALF);
        if (direction.getAxis() == Direction.Axis.Y) {
            if (half == DoubleBlockHalf.LOWER && direction == Direction.UP && !neighborState.is(this)) {
                return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
            }
            if (half == DoubleBlockHalf.UPPER && direction == Direction.DOWN && !neighborState.is(this)) {
                return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
            }
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        BlockPos basePos = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        return useEnquiry(EnquiryScreenType.CLASSIC, state, level, basePos, player) ? InteractionResult.SUCCESS : InteractionResult.PASS;
    }
}
