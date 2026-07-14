package com.lx862.jcm.mod.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

public final class SpotLampBlock extends Block {
    public static final BooleanProperty CEILING = BooleanProperty.create("ceiling");
    public static final BooleanProperty LIT = BlockStateProperties.LIT;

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
        return defaultBlockState().setValue(CEILING, context.getClickedFace() == net.minecraft.core.Direction.DOWN);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide() || !player.isHolding(org.mtr.registry.Items.BRUSH.get().asItem())) {
            return level.isClientSide() ? InteractionResult.SUCCESS : InteractionResult.PASS;
        }

        level.setBlock(pos, state.cycle(LIT), Block.UPDATE_ALL);
        return InteractionResult.CONSUME;
    }
}
