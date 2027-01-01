package com.lx862.jcm.mod.block;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraft.util.RandomSource;
import org.joml.Vector3f;

public final class LightBlock extends Block {
    public static final IntegerProperty LIGHT_LEVEL = IntegerProperty.create("level", 0, 15);

    public LightBlock(BlockBehaviour.Properties properties) {
        super(properties.lightLevel(state -> state.getValue(LIGHT_LEVEL)));
        registerDefaultState(stateDefinition.any().setValue(LIGHT_LEVEL, 15));
    }

    @Override
    protected MapCodec<? extends Block> codec() {
        return simpleCodec(LightBlock::new);
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(LIGHT_LEVEL);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.empty();
    }

    @Override
    protected boolean propagatesSkylightDown(BlockState state, BlockGetter reader, BlockPos pos) {
        return true;
    }

    @Override
    public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource random) {
        boolean nearbyHoldingPlayer = level.players().stream()
                .anyMatch(player -> player.isHolding(asItem()) && player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D) <= 64.0D);
        if (!nearbyHoldingPlayer) {
            return;
        }

        double x = pos.getX() + 0.2D + random.nextDouble() * 0.6D;
        double y = pos.getY() + 0.2D + random.nextDouble() * 0.6D;
        double z = pos.getZ() + 0.2D + random.nextDouble() * 0.6D;
        float brightness = 0.35F + state.getValue(LIGHT_LEVEL) / 30.0F;
        level.addParticle(new DustParticleOptions(new Vector3f(1.0F, 0.92F, 0.55F), brightness), x, y, z, 0.0D, 0.0D, 0.0D);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        if (!player.isHolding(asItem())) {
            return InteractionResult.PASS;
        }

        if (!player.mayBuild() || !level.mayInteract(player, pos)) return InteractionResult.PASS;
        int currentLevel = state.getValue(LIGHT_LEVEL);
        int nextLevel = currentLevel >= 15 ? 0 : currentLevel + 1;
        BlockState newState = state.setValue(LIGHT_LEVEL, nextLevel);
        level.setBlock(pos, newState, Block.UPDATE_ALL);
        player.displayClientMessage(Component.translatable("hud.jsblock.light_block.success", nextLevel), true);
        return InteractionResult.CONSUME;
    }
}
