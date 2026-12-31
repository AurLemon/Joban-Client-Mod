package com.lx862.jcm.mod.networking;

import com.lx862.jcm.mod.blockentity.SubsidyMachineBlockEntity;
import com.lx862.jcm.mod.networking.payload.SubsidyMachineSavePayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.mtr.registry.Items;

public final class SubsidyMachinePayloadHandler {
    private SubsidyMachinePayloadHandler() {
    }

    public static void handleSave(SubsidyMachineSavePayload payload, net.neoforged.neoforge.network.handling.IPayloadContext context) {
        Player contextPlayer = context.player();
        if (!(contextPlayer instanceof ServerPlayer player)) {
            return;
        }

        if (!canConfigure(player, payload.blockPos())) {
            return;
        }

        if (payload.subsidyAmount() < 0 || payload.cooldown() < 0) return;
        BlockEntity blockEntity = player.level().getBlockEntity(payload.blockPos());
        if (blockEntity instanceof SubsidyMachineBlockEntity subsidyMachineBlockEntity) {
            subsidyMachineBlockEntity.setData(payload.subsidyAmount(), payload.cooldown());
            subsidyMachineBlockEntity.setChanged();
        }
    }

    static boolean canConfigure(ServerPlayer player, net.minecraft.core.BlockPos pos) {
        return player.mayBuild() && !player.isSpectator() && player.isHolding(Items.BRUSH.get())
                && player.serverLevel().hasChunkAt(pos) && player.canInteractWithBlock(pos, 1)
                && player.serverLevel().mayInteract(player, pos);
    }
}
