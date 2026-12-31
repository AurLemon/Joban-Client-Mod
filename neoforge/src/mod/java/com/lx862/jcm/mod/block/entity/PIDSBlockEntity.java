package com.lx862.jcm.mod.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.protocol.game.ClientboundBlockEntityDataPacket;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import java.util.ArrayList;
import java.util.Arrays;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;

public abstract class PIDSBlockEntity extends BlockEntity {
    private final String[] customMessages;
    private final boolean[] rowHidden;
    private boolean hidePlatformNumber;
    private String pidsPresetId;
    private final LongAVLTreeSet platformIds = new LongAVLTreeSet();

    public PIDSBlockEntity(BlockEntityType<?> blockEntityType, BlockPos blockPos, BlockState blockState) {
        super(blockEntityType, blockPos, blockState);
        this.customMessages = new String[getRowAmount()];
        this.rowHidden = new boolean[getRowAmount()];
        this.pidsPresetId = getDefaultPresetId();
    }

    @Override
    protected void loadAdditional(CompoundTag compoundTag, HolderLookup.Provider registries) {
        super.loadAdditional(compoundTag, registries);
        for (int i = 0; i < getRowAmount(); i++) {
            this.customMessages[i] = compoundTag.getString("message" + i);
            this.rowHidden[i] = compoundTag.getBoolean("hide_arrival" + i);
        }

        platformIds.clear();
        final long[] platformIdsArray = compoundTag.getLongArray("platform_ids");
        for (final long platformId : platformIdsArray) {
            platformIds.add(platformId);
        }

        this.hidePlatformNumber = compoundTag.getBoolean("hide_platform_number");
        this.pidsPresetId = compoundTag.getString("preset_id");
    }

    @Override
    protected void saveAdditional(CompoundTag compoundTag, HolderLookup.Provider registries) {
        super.saveAdditional(compoundTag, registries);
        writeDisplayData(compoundTag);
    }

    @Override
    public CompoundTag getUpdateTag(HolderLookup.Provider registries) {
        CompoundTag tag = new CompoundTag();
        writeDisplayData(tag);
        return tag;
    }

    @Override
    public ClientboundBlockEntityDataPacket getUpdatePacket() {
        return ClientboundBlockEntityDataPacket.create(this);
    }

    protected void writeDisplayData(CompoundTag compoundTag) {
        for (int i = 0; i < getRowAmount(); i++) {
            String customMessage = this.customMessages[i] == null ? "" : this.customMessages[i];
            boolean rowHidden = this.rowHidden[i];
            compoundTag.putString("message" + i, customMessage);
            compoundTag.putBoolean("hide_arrival" + i, rowHidden);
        }

        compoundTag.putLongArray("platform_ids", new ArrayList<>(platformIds));
        compoundTag.putBoolean("hide_platform_number", hidePlatformNumber);
        compoundTag.putString("preset_id", this.pidsPresetId);
    }

    public String[] getCustomMessages() {
        return this.customMessages;
    }

    public LongAVLTreeSet getPlatformIds() {
        return platformIds;
    }

    public boolean[] getRowHidden() {
        return this.rowHidden;
    }

    public boolean platformNumberHidden() {
        return this.hidePlatformNumber;
    }

    public void setData(String[] customMessages, LongAVLTreeSet filteredPlatforms, boolean[] rowHidden, boolean hidePlatformNumber, String pidsPresetId) {
        Arrays.fill(this.customMessages, "");
        Arrays.fill(this.rowHidden, false);
        System.arraycopy(customMessages, 0, this.customMessages, 0, Math.min(this.customMessages.length, customMessages.length));
        System.arraycopy(rowHidden, 0, this.rowHidden, 0, Math.min(this.rowHidden.length, rowHidden.length));
        this.hidePlatformNumber = hidePlatformNumber;
        this.pidsPresetId = pidsPresetId == null ? "" : pidsPresetId;
        this.platformIds.clear();
        this.platformIds.addAll(filteredPlatforms);
        setChanged();
        if (level != null && !level.isClientSide()) {
            BlockState state = getBlockState();
            level.sendBlockUpdated(worldPosition, state, state, Block.UPDATE_CLIENTS);
        }
    }

    public String getPresetId() {
        return pidsPresetId.isEmpty() ? getDefaultPresetId() : pidsPresetId;
    }

    public abstract String getPIDSType();

    public abstract String getDefaultPresetId();

    public abstract int getRowAmount();

    /**
     * The two halves intentionally use opposite facings. North/east is the
     * canonical half used by the original renderer as its display origin.
     */
    public boolean isKeyBlock() {
        if (level == null) {
            return true;
        }

        BlockState state = getBlockState();
        if (!state.hasProperty(com.lx862.jcm.mod.block.JCMPIDSBlock.FACING)) {
            return true;
        }
        return switch (state.getValue(com.lx862.jcm.mod.block.JCMPIDSBlock.FACING)) {
            case NORTH, EAST -> true;
            case SOUTH, WEST -> false;
            default -> true;
        };
    }
}
