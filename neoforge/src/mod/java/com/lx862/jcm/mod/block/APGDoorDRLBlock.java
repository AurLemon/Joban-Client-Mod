package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.block.entity.APGDoorDRLBlockEntity;
import com.lx862.jcm.mod.registry.JCMItems;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.mtr.block.BlockPSDAPGDoorBase;
import org.mtr.block.IBlock;
import org.mtr.generated.lang.TranslationProvider;

public final class APGDoorDRLBlock extends BlockPSDAPGDoorBase {
    public APGDoorDRLBlock(BlockBehaviour.Properties properties) {
        super(properties.dynamicShape());
    }

    @Override
    protected boolean isAPG() {
        return true;
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighborState, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        boolean vertical = direction == (state.getValue(HALF) == DoubleBlockHalf.UPPER ? Direction.DOWN : Direction.UP);
        boolean horizontal = direction == IBlock.getSideDirection(state);
        if ((vertical || horizontal) && (!neighborState.is(this)
                || neighborState.getValue(BlockStateProperties.HORIZONTAL_FACING) != state.getValue(BlockStateProperties.HORIZONTAL_FACING)
                || (neighborState.getValue(HALF) == state.getValue(HALF)) != horizontal
                || (neighborState.getValue(SIDE) == state.getValue(SIDE)) != vertical)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighborState, level, pos, neighborPos);
    }

    // MTR searches both sides of the clicked block, which can include a different door.
    private List<BlockPos> doorParts(Level level, BlockPos pos, BlockState state) {
        Direction facing = state.getValue(BlockStateProperties.HORIZONTAL_FACING);
        BlockPos base = state.getValue(HALF) == DoubleBlockHalf.UPPER ? pos.below() : pos;
        if (state.getValue(SIDE) == EnumSide.RIGHT) {
            base = base.relative(facing.getCounterClockWise());
        }
        List<BlockPos> parts = new ArrayList<>(4);
        for (int x = 0; x < 2; x++) {
            for (int y = 0; y < 2; y++) {
                BlockPos target = base.relative(facing.getClockWise(), x).above(y);
                if (!level.hasChunkAt(target)) return List.of();
                BlockState part = level.getBlockState(target);
                if (!part.is(this) || part.getValue(BlockStateProperties.HORIZONTAL_FACING) != facing
                        || part.getValue(HALF) != (y == 0 ? DoubleBlockHalf.LOWER : DoubleBlockHalf.UPPER)
                        || part.getValue(SIDE) != (x == 0 ? EnumSide.LEFT : EnumSide.RIGHT)) {
                    return List.of();
                }
                parts.add(target);
            }
        }
        return parts;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.mayBuild() || player.isSpectator()) return InteractionResult.PASS;
        return IBlock.checkHoldingBrush(level, player, () -> {
            List<BlockPos> parts = doorParts(level, pos, state);
            if (parts.isEmpty() || parts.stream().anyMatch(part -> !level.mayInteract(player, part))) return;
            boolean unlock = !state.getValue(UNLOCKED);
            for (BlockPos part : parts) {
                level.setBlockAndUpdate(part, level.getBlockState(part).setValue(UNLOCKED, unlock));
            }
            player.displayClientMessage((unlock ? TranslationProvider.GUI_MTR_PSD_APG_DOOR_UNLOCKED
                    : TranslationProvider.GUI_MTR_PSD_APG_DOOR_LOCKED).getText(), true);
        });
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // Both MTR parent classes clear inferred positions, including below the right upper half.
        if (player.isCreative() && !level.isClientSide && doorParts(level, pos, state).isEmpty()) {
            return state;
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(BlockStateProperties.HORIZONTAL_FACING,
                rotation.rotate(IBlock.getStatePropertySafe(state, BlockStateProperties.HORIZONTAL_FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        BlockState rotated = state.rotate(mirror.getRotation(IBlock.getStatePropertySafe(state, BlockStateProperties.HORIZONTAL_FACING)));
        if (mirror == Mirror.NONE) {
            return rotated;
        }
        IBlock.EnumSide side = IBlock.getStatePropertySafe(rotated, SIDE);
        return rotated.setValue(SIDE, side == IBlock.EnumSide.LEFT ? IBlock.EnumSide.RIGHT : IBlock.EnumSide.LEFT);
    }

    @Override
    public Item asItem() {
        return JCMItems.APG_DOOR_DRL.get();
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new APGDoorDRLBlockEntity(pos, state);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        int height = IBlock.getStatePropertySafe(state, HALF) == IBlock.DoubleBlockHalf.UPPER ? 2 : 16;
        return IBlock.getVoxelShapeByDirection(0.0, 0.0, 0.0, 16.0, height, 4.0, IBlock.getStatePropertySafe(state, BlockStateProperties.HORIZONTAL_FACING));
    }

    @Override
    public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        BlockEntity blockEntity = level.getBlockEntity(pos);
        // MTR animates these doors on the client. The server would always see a closed door.
        if (!(blockEntity instanceof APGDoorDRLBlockEntity apgDoor)
                || apgDoor.getLevel() == null || !apgDoor.getLevel().isClientSide()) {
            return Shapes.empty();
        }

        if (apgDoor.getDoorValue() == 0.0) {
            int height = IBlock.getStatePropertySafe(state, HALF) == IBlock.DoubleBlockHalf.UPPER ? 9 : 16;
            return IBlock.getVoxelShapeByDirection(0.0, 0.0, 0.0, 16.0, height, 4.0, IBlock.getStatePropertySafe(state, BlockStateProperties.HORIZONTAL_FACING));
        }
        return Shapes.empty();
    }
}
