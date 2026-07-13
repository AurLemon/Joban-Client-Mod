package com.lx862.jcm.mod.block.entity;

import com.lx862.jcm.mod.registry.JCMBlockEntities;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public final class KCRStationNameSignBlockEntity extends BlockEntity {
    private final boolean stationColored;

    public KCRStationNameSignBlockEntity(BlockPos pos, BlockState blockState, boolean stationColored) {
        super(stationColored ? JCMBlockEntities.KCR_STATION_NAME_SIGN_STATION_COLOR.get() : JCMBlockEntities.KCR_STATION_NAME_SIGN.get(), pos, blockState);
        this.stationColored = stationColored;
    }

    public boolean isStationColored() {
        return stationColored;
    }
}
