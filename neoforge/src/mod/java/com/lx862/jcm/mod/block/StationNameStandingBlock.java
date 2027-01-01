package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.block.entity.StationNameStandingBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Mirror;
import net.minecraft.world.level.block.Rotation;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.mtr.block.BlockStationNameTallStanding;
import org.mtr.block.IBlock;

import static net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;

public final class StationNameStandingBlock extends BlockStationNameTallStanding {
    public StationNameStandingBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public Item asItem() {
        return org.mtr.registry.Blocks.STATION_NAME_TALL_STANDING.get().asItem();
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        BlockPos pos = context.getClickedPos();
        Level level = context.getLevel();
        if (level.isOutsideBuildHeight(pos.above(2))) return null;
        Player player = context.getPlayer();
        if (player != null && (!level.mayInteract(player, pos.above()) || !level.mayInteract(player, pos.above(2)))) return null;
        return super.getStateForPlacement(context);
    }

    private boolean matches(BlockState state, BlockState other, int index) {
        return other.is(this) && other.getValue(THIRD).ordinal() == index
                && other.getValue(HORIZONTAL_FACING) == state.getValue(HORIZONTAL_FACING);
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (!player.mayBuild()) return InteractionResult.PASS;
        BlockPos base = pos.below(state.getValue(THIRD).ordinal());
        for (int i = 0; i < 3; i++) {
            BlockPos part = base.above(i);
            if (!matches(state, level.getBlockState(part), i) || !level.mayInteract(player, part)) return InteractionResult.PASS;
        }
        return super.useWithoutItem(state, level, pos, player, hit);
    }

    @Override
    public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
        // MTR removes the inferred lower block without checking a damaged structure.
        if (player.isCreative() && !level.isClientSide()) {
            BlockPos base = pos.below(state.getValue(THIRD).ordinal());
            if (!matches(state, level.getBlockState(base), 0)) return state;
        }
        return super.playerWillDestroy(level, pos, state, player);
    }

    @Override
    protected BlockState updateShape(BlockState state, Direction direction, BlockState neighbor, LevelAccessor level, BlockPos pos, BlockPos neighborPos) {
        int index = state.getValue(THIRD).ordinal() + direction.getStepY();
        if (direction.getAxis() == Direction.Axis.Y && index >= 0 && index < 3 && !matches(state, neighbor, index)) {
            return Blocks.AIR.defaultBlockState();
        }
        return super.updateShape(state, direction, neighbor, level, pos, neighborPos);
    }

    @Override
    protected BlockState rotate(BlockState state, Rotation rotation) {
        return state.setValue(HORIZONTAL_FACING, rotation.rotate(state.getValue(HORIZONTAL_FACING)));
    }

    @Override
    protected BlockState mirror(BlockState state, Mirror mirror) {
        return state.rotate(mirror.getRotation(state.getValue(HORIZONTAL_FACING)));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return state.getValue(THIRD) == IBlock.EnumThird.LOWER ? new StationNameStandingBlockEntity(pos, state) : null;
    }
}
