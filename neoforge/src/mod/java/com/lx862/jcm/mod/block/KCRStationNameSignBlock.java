package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.block.entity.KCRStationNameSignBlockEntity;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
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
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.mtr.block.IBlock;

public final class KCRStationNameSignBlock extends BaseEntityBlock implements EntityBlock {
    private static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    private static final BooleanProperty EXIT_ON_LEFT = BooleanProperty.create("exit_on_left");

    private final boolean stationColored;

    public KCRStationNameSignBlock(BlockBehaviour.Properties properties, boolean stationColored) {
        super(properties);
        this.stationColored = stationColored;
        registerDefaultState(stateDefinition.any()
                .setValue(FACING, Direction.NORTH)
                .setValue(EXIT_ON_LEFT, true));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(properties -> new KCRStationNameSignBlock(properties, stationColored));
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING, EXIT_ON_LEFT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        if (context.getLevel().isEmptyBlock(context.getClickedPos().above())) return null;
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(EXIT_ON_LEFT, true);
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
        return IBlock.getVoxelShapeByDirection(-7, 2, 5.5, 23, 16, 10.5, IBlock.getStatePropertySafe(state, FACING));
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (!player.isHolding(org.mtr.registry.Items.BRUSH.get().asItem()) || !player.mayBuild()
                || !level.mayInteract(player, pos)) return InteractionResult.PASS;
        return IBlock.checkHoldingBrush(level, player, () -> {
            level.setBlock(pos, state.cycle(EXIT_ON_LEFT), UPDATE_ALL);
            player.displayClientMessage(net.minecraft.network.chat.Component.translatable("hud.jsblock.kcr_name_sign.success"), true);
        });
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor,
                                     net.minecraft.world.level.LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == Direction.UP && neighbor.isAir()) return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new KCRStationNameSignBlockEntity(pos, state, stationColored);
    }

    public static boolean exitOnLeft(BlockState state) {
        return state.hasProperty(EXIT_ON_LEFT) && state.getValue(EXIT_ON_LEFT);
    }
}
