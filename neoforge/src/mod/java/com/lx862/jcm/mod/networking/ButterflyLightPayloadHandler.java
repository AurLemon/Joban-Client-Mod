package com.lx862.jcm.mod.networking;

import com.lx862.jcm.mod.blockentity.ButterflyLightBlockEntity;
import com.lx862.jcm.mod.networking.payload.ButterflyLightSavePayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class ButterflyLightPayloadHandler {
    private ButterflyLightPayloadHandler() {
    }

    public static void handleSave(ButterflyLightSavePayload payload, net.neoforged.neoforge.network.handling.IPayloadContext context) {
        Player contextPlayer = context.player();
        if (!(contextPlayer instanceof ServerPlayer player)) {
            return;
        }

        if (!SubsidyMachinePayloadHandler.canConfigure(player, payload.blockPos())) {
            return;
        }

        if (payload.secondsToBlink() < 0) return;
        BlockEntity blockEntity = player.level().getBlockEntity(payload.blockPos());
        if (blockEntity instanceof ButterflyLightBlockEntity butterflyLightBlockEntity) {
            butterflyLightBlockEntity.setData(payload.secondsToBlink());
        }
    }
}
