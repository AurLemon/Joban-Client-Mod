package com.lx862.jcm.mod.networking;

import com.lx862.jcm.mod.blockentity.SoundLooperBlockEntity;
import com.lx862.jcm.mod.networking.payload.SoundLooperSavePayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;

public final class SoundLooperPayloadHandler {
    private SoundLooperPayloadHandler() {
    }

    public static void handleSave(SoundLooperSavePayload payload, net.neoforged.neoforge.network.handling.IPayloadContext context) {
        Player contextPlayer = context.player();
        if (!(contextPlayer instanceof ServerPlayer player)) {
            return;
        }

        if (!SubsidyMachinePayloadHandler.canConfigure(player, payload.blockPos())) {
            return;
        }

        BlockEntity blockEntity = player.level().getBlockEntity(payload.blockPos());
        if (blockEntity instanceof SoundLooperBlockEntity soundLooperBlockEntity) {
            soundLooperBlockEntity.setData(
                    payload.soundId(),
                    payload.soundCategory(),
                    payload.repeatTick(),
                    payload.volume(),
                    payload.needRedstone(),
                    payload.limitRange(),
                    payload.corner1(),
                    payload.corner2());
            soundLooperBlockEntity.setChanged();
        }
    }
}
