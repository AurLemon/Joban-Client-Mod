package com.lx862.jcm.mod.networking;

import com.lx862.jcm.mod.blockentity.OperatorButtonBlockEntity;
import com.lx862.jcm.mod.networking.payload.OperatorButtonSavePayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class OperatorButtonPayloadHandler {
    private OperatorButtonPayloadHandler() {
    }

    public static void handleSave(OperatorButtonSavePayload payload, net.neoforged.neoforge.network.handling.IPayloadContext context) {
        Player contextPlayer = context.player();
        if (!(contextPlayer instanceof ServerPlayer player)) {
            return;
        }

        if (!SubsidyMachinePayloadHandler.canConfigure(player, payload.blockPos())) {
            return;
        }

        if (payload.keyRequirements().length != 4) return;
        BlockEntity blockEntity = player.level().getBlockEntity(payload.blockPos());
        if (blockEntity instanceof OperatorButtonBlockEntity operatorButtonBlockEntity) {
            operatorButtonBlockEntity.setKeyRequirements(payload.keyRequirements());
            operatorButtonBlockEntity.setChanged();
        }
    }
}
