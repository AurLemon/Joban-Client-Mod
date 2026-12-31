package com.lx862.jcm.mod.block;

import net.minecraft.world.level.block.Block;
import com.lx862.jcm.mod.block.entity.StationNameStandingBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import org.mtr.block.IBlock;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class StationNameStandingBlock extends BaseEntityBlock implements EntityBlock {
    private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final EnumProperty<ThirdPart> THIRD = EnumProperty.create("third", ThirdPart.class);

    public StationNameStandingBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(THIRD, ThirdPart.LOWER));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(StationNameStandingBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING, THIRD);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (!level.getBlockState(pos.above()).canBeReplaced(context) || !level.getBlockState(pos.above(2)).canBeReplaced(context)) {
            return null;
        }
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(THIRD, ThirdPart.LOWER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (level.isClientSide()) {
            return;
        }
        BlockState sameFacing = state.setValue(FACING, state.getValue(FACING));
        level.setBlock(pos.above(), sameFacing.setValue(THIRD, ThirdPart.MIDDLE), UPDATE_ALL);
        level.setBlock(pos.above(2), sameFacing.setValue(THIRD, ThirdPart.UPPER), UPDATE_ALL);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.player.Player player) {
        // In survival, neighbor updates remove the other parts and the loot table selects the owner.
        if (player.isCreative() && !level.isClientSide()) {
            BlockPos basePos = switch (state.getValue(THIRD)) {
                case LOWER -> pos;
                case MIDDLE -> pos.below();
                case UPPER -> pos.below(2);
            };
            for (int i = 0; i < 3; i++) {
                BlockPos targetPos = basePos.above(i);
                if (!targetPos.equals(pos) && level.getBlockState(targetPos).is(this)) {
                    level.setBlock(targetPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
                        Block.UPDATE_CLIENTS | Block.UPDATE_KNOWN_SHAPE | Block.UPDATE_SUPPRESS_DROPS);
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        ThirdPart part = state.getValue(THIRD);
        boolean missingSupport =
                (part == ThirdPart.LOWER && direction == Direction.UP && !neighborState.is(this))
                        || (part == ThirdPart.MIDDLE && ((direction == Direction.UP || direction == Direction.DOWN) && !neighborState.is(this)))
                        || (part == ThirdPart.UPPER && direction == Direction.DOWN && !neighborState.is(this));
        if (missingSupport) {
            return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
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
        Direction facing = state.getValue(FACING);
        return switch (state.getValue(THIRD)) {
            case LOWER -> Shapes.or(
                    IBlock.getVoxelShapeByDirection(1, 0, 0, 2, 16, 1, facing),
                    IBlock.getVoxelShapeByDirection(14, 0, 0, 15, 16, 1, facing));
            case MIDDLE -> IBlock.getVoxelShapeByDirection(1, 0, 0, 15, 16, 1, facing);
            case UPPER -> IBlock.getVoxelShapeByDirection(1, 0, 0, 15, 6, 1, facing);
        };
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(THIRD) == ThirdPart.LOWER ? new StationNameStandingBlockEntity(pos, state) : null;
    }

    public enum ThirdPart implements StringRepresentable {
        LOWER,
        MIDDLE,
        UPPER;

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }
    }
}
