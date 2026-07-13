package com.lx862.jcm.mod.block;

import com.lx862.jcm.mod.blockentity.SoundLooperBlockEntity;
import com.lx862.jcm.mod.networking.payload.OpenSoundLooperScreenPayload;
import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BaseEntityBlock;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityTicker;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.neoforged.neoforge.network.PacketDistributor;
import org.mtr.block.IBlock;
import com.lx862.jcm.mod.registry.JCMBlockEntities;

public final class SoundLooperBlock extends BaseEntityBlock implements EntityBlock {
    public SoundLooperBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BaseEntityBlock> codec() {
        return simpleCodec(SoundLooperBlock::new);
    }

    @Override
    protected RenderShape getRenderShape(BlockState state) {
        return RenderShape.MODEL;
    }

    @Override
    protected VoxelShape getShape(BlockState state, net.minecraft.world.level.BlockGetter level, BlockPos pos, CollisionContext context) {
        return Shapes.block();
    }

    @Override
    protected InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hitResult) {
        if (level.isClientSide()) {
            return InteractionResult.SUCCESS;
        }

        BlockEntity blockEntity = level.getBlockEntity(pos);
        if (!(blockEntity instanceof SoundLooperBlockEntity soundLooperBlockEntity)) {
            return InteractionResult.PASS;
        }

        if (!player.isHolding(org.mtr.registry.Items.BRUSH.get().asItem())) {
            return InteractionResult.PASS;
        }

        return IBlock.checkHoldingBrush(level, player, () -> {
            if (player instanceof ServerPlayer serverPlayer) {
                PacketDistributor.sendToPlayer(
                        serverPlayer,
                        new OpenSoundLooperScreenPayload(
                                pos,
                                soundLooperBlockEntity.getCorner1(),
                                soundLooperBlockEntity.getCorner2(),
                                soundLooperBlockEntity.getSoundId(),
                                soundLooperBlockEntity.getSoundCategory(),
                                soundLooperBlockEntity.getRepeatTick(),
                                soundLooperBlockEntity.getVolume(),
                                soundLooperBlockEntity.isNeedRedstone(),
                                soundLooperBlockEntity.isLimitRange()));
            }
        });
    }

    @Override
    public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
        return new SoundLooperBlockEntity(pos, state);
    }

    @Override
    public <T extends BlockEntity> BlockEntityTicker<T> getTicker(Level level, BlockState state, BlockEntityType<T> blockEntityType) {
        return createTickerHelper(blockEntityType, JCMBlockEntities.SOUND_LOOPER.get(), level.isClientSide ? null : SoundLooperBlockEntity::tick);
    }
}
