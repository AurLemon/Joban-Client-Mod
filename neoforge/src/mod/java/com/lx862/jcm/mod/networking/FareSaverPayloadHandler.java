package com.lx862.jcm.mod.networking;

import com.lx862.jcm.mod.blockentity.FareSaverBlockEntity;
import com.lx862.jcm.mod.networking.payload.FareSaverSavePayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class FareSaverPayloadHandler {
    private FareSaverPayloadHandler() {
    }

    public static void handleSave(FareSaverSavePayload payload, net.neoforged.neoforge.network.handling.IPayloadContext context) {
        Player contextPlayer = context.player();
        if (!(contextPlayer instanceof ServerPlayer player)) {
            return;
        }

        if (!SubsidyMachinePayloadHandler.canConfigure(player, payload.blockPos())) {
            return;
        }

        if (payload.discount() < 0 || payload.discount() > FareSaverSavePayload.MAX_DISCOUNT || payload.prefix().length() > 4) return;
        BlockEntity blockEntity = player.level().getBlockEntity(payload.blockPos());
        if (blockEntity instanceof FareSaverBlockEntity fareSaverBlockEntity) {
            fareSaverBlockEntity.setData(payload.prefix(), payload.discount());
        }
    }
}
