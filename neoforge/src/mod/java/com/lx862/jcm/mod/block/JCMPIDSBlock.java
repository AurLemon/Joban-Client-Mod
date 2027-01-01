package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.block.entity.PIDSBlockEntity;
import com.lx862.jcm.mod.networking.payload.OpenPidsConfigScreenPayload;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;
import org.mtr.block.IBlock;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;

public abstract class JCMPIDSBlock extends BaseEntityBlock implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;

    protected JCMPIDSBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction facing = context.getHorizontalDirection().getOpposite();
        BlockState baseState = defaultBlockState().setValue(FACING, facing);
        if (!hasSecondBlock()) {
            return baseState;
        }
        BlockPos otherPos = context.getClickedPos().relative(facing);
        Level level = context.getLevel();
        Player player = context.getPlayer();
        if (!level.getWorldBorder().isWithinBounds(otherPos) || !level.hasChunkAt(otherPos)
                || (player != null && !level.mayInteract(player, otherPos))) return null;
        return level.getBlockState(otherPos).canBeReplaced(context) ? baseState : null;
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (level.isClientSide()) {
            return;
        }

        if (hasSecondBlock()) {
            Direction facing = state.getValue(FACING);
            level.setBlock(pos.relative(facing), state.setValue(FACING, facing.getOpposite()), Block.UPDATE_ALL);
        }
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // In survival, neighbor updates remove the other parts and the loot table selects the owner.
        Direction facing = state.getValue(FACING);
        if (player.isCreative() && !level.isClientSide() && hasSecondBlock()
                && (facing == Direction.SOUTH || facing == Direction.WEST)) {
            BlockPos otherPos = pos.relative(facing);
            BlockState otherState = level.getBlockState(otherPos);
            if (otherState.is(this) && otherState.getValue(FACING) == state.getValue(FACING).getOpposite()) {
                level.setBlock(otherPos, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(),
                        Block.UPDATE_ALL | Block.UPDATE_SUPPRESS_DROPS);
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        if (hasSecondBlock() && direction == state.getValue(FACING)
                && (!neighborState.is(this) || neighborState.getValue(FACING) != direction.getOpposite())) {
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
        return getShapeByDirection(state.getValue(FACING));
    }

    protected abstract VoxelShape getShapeByDirection(Direction facing);

    protected boolean hasSecondBlock() {
        return true;
    }

    @Override
    public abstract BlockEntity newBlockEntity(BlockPos pos, BlockState state);

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof PIDSBlockEntity pidsBlockEntity)) {
            return InteractionResult.PASS;
        }

        if (!player.isHolding(org.mtr.registry.Items.BRUSH.get().asItem())) {
            return InteractionResult.PASS;
        }

        return IBlock.checkHoldingBrush(level, player, () -> {
            if (player instanceof ServerPlayer serverPlayer) {
                long[] platformIds = new LongArrayList(pidsBlockEntity.getPlatformIds()).toLongArray();
                PacketDistributor.sendToPlayer(
                        serverPlayer,
                        new OpenPidsConfigScreenPayload(
                                pos,
                                pidsBlockEntity.getPIDSType(),
                                pidsBlockEntity.getCustomMessages(),
                                pidsBlockEntity.getRowHidden(),
                                pidsBlockEntity.platformNumberHidden(),
                                pidsBlockEntity.getPresetId(),
                                platformIds));
            }
        });
    }
}
