package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.block.entity.SignalLightInvertedBlockEntity;
import com.lx862.jcm.mod.block.entity.StaticSignalLightBlockEntity;
import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.mtr.block.BlockSignalLightBase;

public final class SignalLightBlock extends BlockSignalLightBase {
    private final SignalLightType type;

    public SignalLightBlock(BlockBehaviour.Properties properties, SignalLightType type) {
        super(properties, 2, 14);
        this.type = type;
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
        if (type != SignalLightType.INVERTED_RED_ABOVE && type != SignalLightType.INVERTED_RED_BELOW) {
            return InteractionResult.PASS;
        }
        if (!player.mayBuild() || !level.mayInteract(player, pos)) return InteractionResult.PASS;
        return super.useWithoutItem(state, level, pos, player, hit);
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

    public enum SignalLightType {
        INVERTED_RED_ABOVE,
        INVERTED_RED_BELOW,
        RED_BELOW,
        RED_TOP,
        GREEN,
        BLUE,
    }
}
