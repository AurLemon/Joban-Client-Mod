package com.lx862.jcm.mod.blockentity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class FareSaverBlockEntity extends BlockEntity {
    private String prefix = "$";
    private int discount = 2;

    public FareSaverBlockEntity(BlockPos pos, BlockState blockState) {
        super(JCMBlockEntities.FARE_SAVER.get(), pos, blockState);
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
        tag.putString("prefix", prefix);
        tag.putInt("discount", discount);
    }

    @Override
    protected void loadAdditional(CompoundTag tag, HolderLookup.Provider registries) {
        super.loadAdditional(tag, registries);
        prefix = tag.contains("prefix") ? tag.getString("prefix") : tag.contains("currency") ? tag.getString("currency") : "$";
        discount = tag.contains("discount") ? tag.getInt("discount") : 2;
    }

    public String getPrefix() {
        return prefix;
    }

    public int getDiscount() {
        return discount;
    }

    public void setData(String prefix, int discount) {
        this.prefix = prefix == null || prefix.isBlank() ? "$" : prefix;
        this.discount = discount;
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, net.minecraft.world.level.block.Block.UPDATE_CLIENTS);
        }
    }
}
