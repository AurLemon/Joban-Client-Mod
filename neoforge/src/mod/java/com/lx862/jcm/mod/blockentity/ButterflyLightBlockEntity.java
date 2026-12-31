package com.lx862.jcm.mod.blockentity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class ButterflyLightBlockEntity extends BlockEntity {
    private int startBlinkingSeconds = 10;

    public ButterflyLightBlockEntity(BlockPos pos, BlockState blockState) {
        super(JCMBlockEntities.BUTTERFLY_LIGHT.get(), pos, blockState);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        return saveWithoutMetadata(registries);
    }

    @Override
    public net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket getUpdatePacket() {
        return net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket.create(this);
    }

    @Override
    protected void saveAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.saveAdditional(tag, registries);
        tag.putInt("seconds_to_blink", startBlinkingSeconds);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        startBlinkingSeconds = tag.contains("seconds_to_blink") ? tag.getInt("seconds_to_blink") : 10;
    }

    public int getStartBlinkingSeconds() {
        return startBlinkingSeconds;
    }

    public void setData(int startBlinkingSeconds) {
        this.startBlinkingSeconds = startBlinkingSeconds;
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
    }
}
