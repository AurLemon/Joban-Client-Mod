package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.blockentity.OperatorButtonBlockEntity;
import com.lx862.jcm.mod.networking.payload.OpenOperatorButtonScreenPayload;
import com.mojang.serialization.MapCodec;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.mtr.block.IBlock;
import net.neoforged.neoforge.network.PacketDistributor;

public final class OperatorButtonBlock extends BaseEntityBlock implements EntityBlock {
    private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final BooleanProperty POWERED = BlockStateProperties.POWERED;
    private static final VoxelShape NORTH_SHAPE = Shapes.box(5 / 16D, 5 / 16D, 0, 11 / 16D, 11.5 / 16D, 0.2 / 16D);
    private final int poweredDurationTicks;

    public OperatorButtonBlock(BlockBehaviour.Properties properties, int poweredDurationTicks) {
        super(properties);
        this.poweredDurationTicks = poweredDurationTicks;
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(POWERED, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(properties -> new OperatorButtonBlock(properties, poweredDurationTicks));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING, POWERED);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState().setValue(FACING, context.getHorizontalDirection().getOpposite());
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
        return switch (state.getValue(FACING)) {
            case EAST -> Shapes.box(15.8 / 16D, 5 / 16D, 5 / 16D, 1, 11.5 / 16D, 11 / 16D);
            case SOUTH -> Shapes.box(5 / 16D, 5 / 16D, 15.8 / 16D, 11 / 16D, 11.5 / 16D, 1);
            case WEST -> Shapes.box(0, 5 / 16D, 5 / 16D, 0.2 / 16D, 11.5 / 16D, 11 / 16D);
            case NORTH, UP, DOWN -> NORTH_SHAPE;
        };
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction supportDirection = state.getValue(FACING).getOpposite();
        BlockPos supportPos = pos.relative(supportDirection);
        return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, state.getValue(FACING));
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        if (direction == state.getValue(FACING).getOpposite() && !canSurvive(state, level, pos)) {
            return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof OperatorButtonBlockEntity operatorButtonBlockEntity)) {
            return InteractionResult.PASS;
        }

        return IBlock.checkHoldingBrush(level, player, () -> {}, () -> {
            if (player instanceof ServerPlayer serverPlayer && isHoldingBrush(player)) {
                PacketDistributor.sendToPlayer(serverPlayer, new OpenOperatorButtonScreenPayload(pos, operatorButtonBlockEntity.getKeyRequirements()));
            } else if (canOpen(operatorButtonBlockEntity, player)) {
                BlockState poweredState = state.setValue(POWERED, true);
                level.setBlock(pos, poweredState, Block.UPDATE_ALL);
                updateRedstone(level, pos, poweredState);
                level.scheduleTick(pos, this, poweredDurationTicks);
            } else {
                player.displayClientMessage(
                        Component.translatable("hud.jsblock.operator_button.fail").withStyle(ChatFormatting.RED),
                        true);
            }
        });
    }

    @Override
    protected void tick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (state.getValue(POWERED)) {
            BlockState resetState = state.setValue(POWERED, false);
            level.setBlock(pos, resetState, Block.UPDATE_ALL);
            updateRedstone(level, pos, resetState);
        }
    }

    @Override
    protected boolean isSignalSource(BlockState state) {
        return true;
    }

    @Override
    protected int getSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return state.getValue(POWERED) ? 15 : 0;
    }

    @Override
    protected int getDirectSignal(BlockState state, BlockGetter level, BlockPos pos, Direction direction) {
        return getSignal(state, level, pos, direction);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new OperatorButtonBlockEntity(pos, state);
    }

    private static boolean canOpen(OperatorButtonBlockEntity blockEntity, Player player) {
        for (ItemStack stack : new ItemStack[]{player.getMainHandItem(), player.getOffhandItem()}) {
            if (blockEntity.canOpen(stack)) {
                return true;
            }
        }
        return false;
    }

    private static boolean isHoldingBrush(Player player) {
        return isBrush(player.getMainHandItem()) || isBrush(player.getOffhandItem());
    }

    private static boolean isBrush(ItemStack stack) {
        return stack.is(org.mtr.registry.Items.BRUSH.get());
    }

    private void updateRedstone(Level level, BlockPos pos, BlockState state) {
        level.updateNeighborsAt(pos, this);
        level.updateNeighborsAt(pos.relative(state.getValue(FACING).getOpposite()), this);
    }
}
