package com.lx862.jcm.mod.block.entity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.AABB;

public final class AutoIronDoorBlockEntity extends BlockEntity {
    private static final int DETECT_RADIUS = 3;

    public AutoIronDoorBlockEntity(BlockPos pos, BlockState blockState) {
        super(JCMBlockEntities.AUTO_IRON_DOOR.get(), pos, blockState);
    }

    public static void tick(net.minecraft.world.level.Level level, BlockPos pos, BlockState state, AutoIronDoorBlockEntity blockEntity) {
        if (level.isClientSide() || state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) != DoubleBlockHalf.LOWER) {
            return;
        }

        AABB box = new AABB(
                pos.getX() - DETECT_RADIUS,
                pos.getY() - DETECT_RADIUS,
                pos.getZ() - DETECT_RADIUS,
                pos.getX() + DETECT_RADIUS + 1,
                pos.getY() + DETECT_RADIUS + 1,
                pos.getZ() + DETECT_RADIUS + 1);
        boolean hasNearbyPlayer = !level.getEntitiesOfClass(Player.class, box).isEmpty();
        boolean opened = state.getValue(BlockStateProperties.OPEN);
        if (hasNearbyPlayer != opened) {
            setDoorOpen(level, pos, hasNearbyPlayer);
        }
    }

    private static void setDoorOpen(net.minecraft.world.level.Level level, BlockPos lowerPos, boolean open) {
        BlockState lowerState = level.getBlockState(lowerPos);
        if (!lowerState.hasProperty(BlockStateProperties.OPEN)) {
            return;
        }
        level.setBlock(lowerPos, lowerState.setValue(BlockStateProperties.OPEN, open), Block.UPDATE_ALL);

        BlockPos upperPos = lowerPos.above();
        BlockState upperState = level.getBlockState(upperPos);
        if (upperState.hasProperty(BlockStateProperties.OPEN)) {
            level.setBlock(upperPos, upperState.setValue(BlockStateProperties.OPEN, open), Block.UPDATE_ALL);
        }
    }
}
