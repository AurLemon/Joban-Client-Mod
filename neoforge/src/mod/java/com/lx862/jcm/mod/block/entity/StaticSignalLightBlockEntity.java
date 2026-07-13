package com.lx862.jcm.mod.block.entity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;

public final class StaticSignalLightBlockEntity extends BlockEntity {
    private final SignalType signalType;

    public StaticSignalLightBlockEntity(BlockEntityType<?> type, SignalType signalType, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
        this.signalType = signalType;
    }

    public SignalType getSignalType() {
        return signalType;
    }

    public enum SignalType {
        BLUE(0xFF2E8BFF, false),
        GREEN(0xFF2EE66B, false),
        RED_BELOW(0xFFFF2A2A, false),
        RED_TOP(0xFFFF2A2A, true);

        private final int color;
        private final boolean top;

        SignalType(int color, boolean top) {
            this.color = color;
            this.top = top;
        }

        public int color() {
            return color;
        }

        public boolean top() {
            return top;
        }
    }
}
