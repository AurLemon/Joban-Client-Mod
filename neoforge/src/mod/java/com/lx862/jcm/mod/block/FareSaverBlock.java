package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.blockentity.FareSaverBlockEntity;
import com.lx862.jcm.mod.networking.payload.OpenFareSaverScreenPayload;
import com.mojang.serialization.MapCodec;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BaseEntityBlock;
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
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;
import org.mtr.block.IBlock;

public final class FareSaverBlock extends BaseEntityBlock implements EntityBlock {
    private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final EnumProperty<ThirdPart> THIRD = EnumProperty.create("third", ThirdPart.class);
    private static final VoxelShape NORTH_SHAPE = Shapes.box(3 / 16D, 0, 6.5 / 16D, 13 / 16D, 1, 9.5 / 16D);
    private static final Map<UUID, Integer> DISCOUNT_LIST = new HashMap<>();

    public FareSaverBlock(BlockBehaviour.Properties properties) {
        super(properties);
        registerDefaultState(stateDefinition.any().setValue(FACING, Direction.NORTH).setValue(THIRD, ThirdPart.LOWER));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(FareSaverBlock::new);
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
                .setValue(FACING, context.getHorizontalDirection().getOpposite())
                .setValue(THIRD, ThirdPart.LOWER);
    }

    @Override
    public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
        if (level.isClientSide()) {
            return;
        }
        BlockState sameFacing = state.setValue(FACING, state.getValue(FACING));
        level.setBlock(pos.above(), sameFacing.setValue(THIRD, ThirdPart.MIDDLE), Block.UPDATE_ALL);
        level.setBlock(pos.above(2), sameFacing.setValue(THIRD, ThirdPart.UPPER), Block.UPDATE_ALL);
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
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return switch (state.getValue(FACING)) {
            case EAST -> Shapes.box(6.5 / 16D, 0, 3 / 16D, 9.5 / 16D, 1, 13 / 16D);
            case SOUTH -> NORTH_SHAPE;
            case WEST -> Shapes.box(6.5 / 16D, 0, 3 / 16D, 9.5 / 16D, 1, 13 / 16D);
            case NORTH, UP, DOWN -> NORTH_SHAPE;
        };
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof FareSaverBlockEntity fareSaverBlockEntity)) {
            return InteractionResult.PASS;
        }

        return IBlock.checkHoldingBrush(level, player, () -> {
            if (player instanceof ServerPlayer serverPlayer) {
                PacketDistributor.sendToPlayer(
                        serverPlayer,
                        new OpenFareSaverScreenPayload(pos, fareSaverBlockEntity.getPrefix(), fareSaverBlockEntity.getDiscount()));
            }
        }, () -> {
            UUID playerUuid = player.getUUID();
            int discount = fareSaverBlockEntity.getDiscount();
            if (DISCOUNT_LIST.containsKey(playerUuid)) {
                player.displayClientMessage(
                        Component.translatable("hud.jsblock.faresaver.fail", DISCOUNT_LIST.get(playerUuid)).withStyle(ChatFormatting.RED),
                        true);
                return;
            }

            DISCOUNT_LIST.put(playerUuid, discount);
            String translationKey = discount > 0 ? "hud.jsblock.faresaver.success" : "hud.jsblock.faresaver.success.sarcasm";
            player.displayClientMessage(Component.translatable(translationKey, discount), true);
        });
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(THIRD) == ThirdPart.LOWER ? new FareSaverBlockEntity(pos, state) : null;
    }

    public static Integer consumeDiscount(UUID playerUuid) {
        return DISCOUNT_LIST.remove(playerUuid);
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
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, net.minecraft.world.entity.player.Player player) {
        if (!level.isClientSide()) {
            BlockPos basePos = switch (state.getValue(THIRD)) {
                case LOWER -> pos;
                case MIDDLE -> pos.below();
                case UPPER -> pos.below(2);
            };
            for (int i = 0; i < 3; i++) {
                BlockPos targetPos = basePos.above(i);
                if (level.getBlockState(targetPos).is(this)) {
                    level.destroyBlock(targetPos, false);
                }
            }
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    private enum ThirdPart implements StringRepresentable {
        LOWER,
        MIDDLE,
        UPPER;

        @Override
        public String getSerializedName() {
            return name().toLowerCase();
        }
    }
}
