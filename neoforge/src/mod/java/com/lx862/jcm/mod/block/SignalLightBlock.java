package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.block.entity.SignalLightInvertedBlockEntity;
import com.lx862.jcm.mod.block.entity.StaticSignalLightBlockEntity;
import com.lx862.jcm.mod.registry.JCMBlockEntities;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.HorizontalDirectionalBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.block.state.properties.DirectionProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.mtr.block.IBlock;

public final class SignalLightBlock extends BaseEntityBlock implements EntityBlock {
    public static final DirectionProperty FACING = BlockStateProperties.HORIZONTAL_FACING;
    public static final BooleanProperty IS_22_5 = BooleanProperty.create("is_22_5");
    public static final BooleanProperty IS_45 = BooleanProperty.create("is_45");

    private final SignalLightType type;
    private final MapCodec<SignalLightBlock> codec = MapCodec.unit(this);

    public SignalLightBlock(BlockBehaviour.Properties properties, SignalLightType type) {
        super(properties);
        this.type = type;
        registerDefaultState(defaultBlockState()
                .setValue(FACING, Direction.NORTH)
                .setValue(IS_22_5, false)
                .setValue(IS_45, false));
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return codec;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<net.minecraft.world.level.block.Block, BlockState> builder) {
        builder.add(FACING, IS_22_5, IS_45);
    }

    @Override
    public BlockState getStateForPlacement(BlockPlaceContext context) {
        return defaultBlockState()
                .setValue(FACING, context.getHorizontalDirection())
                .setValue(IS_22_5, false)
                .setValue(IS_45, false);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return IBlock.getVoxelShapeByDirection(2, 0, 5, 14, 14, 11, IBlock.getStatePropertySafe(state, FACING));
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return switch (type) {
            case INVERTED_RED_ABOVE -> new SignalLightInvertedBlockEntity(JCMBlockEntities.SIGNAL_LIGHT_INVERTED_RED_ABOVE.get(), pos, state);
            case INVERTED_RED_BELOW -> new SignalLightInvertedBlockEntity(JCMBlockEntities.SIGNAL_LIGHT_INVERTED_RED_BELOW.get(), pos, state);
            case RED_BELOW -> new StaticSignalLightBlockEntity(JCMBlockEntities.SIGNAL_LIGHT_RED_BELOW.get(), StaticSignalLightBlockEntity.SignalType.RED_BELOW, pos, state);
            case RED_TOP -> new StaticSignalLightBlockEntity(JCMBlockEntities.SIGNAL_LIGHT_RED_TOP.get(), StaticSignalLightBlockEntity.SignalType.RED_TOP, pos, state);
            case GREEN -> new StaticSignalLightBlockEntity(JCMBlockEntities.SIGNAL_LIGHT_GREEN.get(), StaticSignalLightBlockEntity.SignalType.GREEN, pos, state);
            case BLUE -> new StaticSignalLightBlockEntity(JCMBlockEntities.SIGNAL_LIGHT_BLUE.get(), StaticSignalLightBlockEntity.SignalType.BLUE, pos, state);
        };
    }

    @Override
    protected void neighborChanged(BlockState state, Level level, BlockPos pos, net.minecraft.world.level.block.Block block, BlockPos fromPos, boolean isMoving) {
        super.neighborChanged(state, level, pos, block, fromPos, isMoving);
        if (!level.isClientSide()) {
            BlockEntity blockEntity = level.getBlockEntity(pos);
            if (blockEntity instanceof SignalLightInvertedBlockEntity signalLightInvertedBlockEntity) {
                signalLightInvertedBlockEntity.setPowered(level.hasNeighborSignal(pos));
            }
        }
    }

    public enum SignalLightType {
        INVERTED_RED_ABOVE,
        INVERTED_RED_BELOW,
        RED_BELOW,
        RED_TOP,
        GREEN,
        BLUE,
    }
}
