package com.lx862.jcm.mod.block.entity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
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

    public static void tick(Level level, BlockPos pos, BlockState state, AutoIronDoorBlockEntity blockEntity) {
        if (level.isClientSide() || level.getGameTime() % 5 != 0
                || state.getValue(BlockStateProperties.DOUBLE_BLOCK_HALF) != DoubleBlockHalf.LOWER) {
            return;
        }
        // Upstream checks feet against a radius-three box at each half's integer origin.
        // Use their union once, so the two halves cannot issue competing open/close updates.
        AABB box = new AABB(pos.getX() - DETECT_RADIUS, pos.getY() - DETECT_RADIUS, pos.getZ() - DETECT_RADIUS,
                pos.getX() + DETECT_RADIUS, pos.getY() + 1 + DETECT_RADIUS, pos.getZ() + DETECT_RADIUS);
        boolean open = state.getValue(BlockStateProperties.POWERED)
                || level.players().stream().anyMatch(player -> box.contains(player.position()));
        if (open != state.getValue(BlockStateProperties.OPEN) && state.getBlock() instanceof DoorBlock door) {
            door.setOpen(null, level, state, pos, open);
        }
    }
}
