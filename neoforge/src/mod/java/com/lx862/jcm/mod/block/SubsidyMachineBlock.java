package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.blockentity.SubsidyMachineBlockEntity;
import com.lx862.jcm.mod.networking.payload.OpenSubsidyMachineScreenPayload;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.server.level.ServerPlayer;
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
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.mtr.block.IBlock;
import org.mtr.data.TicketSystem;
import net.neoforged.neoforge.network.PacketDistributor;

public final class SubsidyMachineBlock extends BaseEntityBlock implements EntityBlock {
    private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final Map<UUID, Long> LAST_USE_TICKS = new HashMap<>();

    public static void clearServerState() {
        LAST_USE_TICKS.clear();
    }

    public SubsidyMachineBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SubsidyMachineBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(FACING);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        Direction face = context.getClickedFace();
        return face.getAxis().isVertical() ? null : defaultBlockState().setValue(FACING, face.getOpposite());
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
        return IBlock.getVoxelShapeByDirection(4, 1.25, 0, 12, 14.75, 2, IBlock.getStatePropertySafe(state, FACING));
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        Direction supportDirection = state.getValue(FACING);
        BlockPos supportPos = pos.relative(supportDirection);
        return level.getBlockState(supportPos).isFaceSturdy(level, supportPos, supportDirection.getOpposite());
    }

    @Override
    protected BlockState updateShape(
            BlockState state,
            Direction direction,
            BlockState neighborState,
            LevelAccessor level,
            BlockPos pos,
            BlockPos neighborPos) {
        if (direction == state.getValue(FACING) && !canSurvive(state, level, pos)) {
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
        if (!(blockEntity instanceof SubsidyMachineBlockEntity subsidyMachineBlockEntity)) {
            return InteractionResult.PASS;
        }

        return IBlock.checkHoldingBrush(level, player, () -> {
            if (player instanceof ServerPlayer serverPlayer) {
                PacketDistributor.sendToPlayer(
                        serverPlayer,
                        new OpenSubsidyMachineScreenPayload(pos, subsidyMachineBlockEntity.getSubsidyAmount(), subsidyMachineBlockEntity.getCooldown()));
            }
        }, () -> {
            long currentTick = level.getGameTime();
            Long previous = LAST_USE_TICKS.get(player.getUUID());
            long elapsedSeconds = previous == null ? Long.MAX_VALUE : Math.max(0, currentTick - previous) / 20L;
            int cooldown = subsidyMachineBlockEntity.getCooldown();

            if (elapsedSeconds >= cooldown) {
                LAST_USE_TICKS.put(player.getUUID(), currentTick);
                TicketSystem.addBalance(level, player, subsidyMachineBlockEntity.getSubsidyAmount());
                int finalBalance = TicketSystem.getBalance(level, player);
                player.displayClientMessage(
                        Component.translatable(
                                "hud.jsblock.subsidy_machine.success",
                                subsidyMachineBlockEntity.getSubsidyAmount(),
                                finalBalance),
                        true);
            } else {
                long remainingSeconds = Math.max(0, cooldown - elapsedSeconds);
                player.displayClientMessage(
                        Component.translatable("hud.jsblock.subsidy_machine.fail", remainingSeconds).withStyle(ChatFormatting.RED),
                        true);
            }
        });
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SubsidyMachineBlockEntity(pos, state);
    }
}
