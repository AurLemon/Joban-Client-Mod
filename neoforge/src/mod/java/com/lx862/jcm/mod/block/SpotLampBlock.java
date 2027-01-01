package com.lx862.jcm.mod.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public final class SpotLampBlock extends Block {
    public static final BooleanProperty CEILING = BooleanProperty.create("ceiling");
    public static final BooleanProperty LIT = BlockStateProperties.POWERED;
    private static final VoxelShape GROUND_SHAPE = Block.box(4.0D, 0.0D, 4.0D, 12.0D, 0.25D, 12.0D);
    private static final VoxelShape CEILING_SHAPE = Block.box(4.0D, 15.75D, 4.0D, 12.0D, 16.0D, 12.0D);

    public SpotLampBlock(BlockBehaviour.Properties properties) {
        super(properties.lightLevel(state -> state.getValue(LIT) ? 15 : 0));
        registerDefaultState(stateDefinition.any().setValue(CEILING, false).setValue(LIT, true));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(SpotLampBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(CEILING, LIT);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        boolean ceiling = !context.getLevel().getBlockState(pos.above()).isAir();
        return ceiling || !context.getLevel().getBlockState(pos.below()).isAir()
                ? defaultBlockState().setValue(CEILING, ceiling) : null;
    }

    @Override
    protected boolean canSurvive(BlockState state, LevelReader level, BlockPos pos) {
        return !level.getBlockState(state.getValue(CEILING) ? pos.above() : pos.below()).isAir();
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState,
            LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        if (direction == (state.getValue(CEILING) ? Direction.UP : Direction.DOWN) && neighborState.isAir()) {
            return net.minecraft.world.level.block.Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return state.getValue(CEILING) ? CEILING_SHAPE : GROUND_SHAPE;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide() || !player.isHolding(org.mtr.registry.Items.BRUSH.get().asItem())) {
            return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }

        if (!player.mayBuild() || !level.mayInteract(player, pos)) return InteractionResult.PASS;
        level.setBlock(pos, state.cycle(LIT), Block.UPDATE_ALL);
        return InteractionResult.CONSUME;
    }
}
