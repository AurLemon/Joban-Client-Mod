package com.lx862.jcm.mod.networking;

import com.lx862.jcm.mod.blockentity.SubsidyMachineBlockEntity;
import com.lx862.jcm.mod.networking.payload.SubsidyMachineSavePayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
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

        if (!canConfigure(player)) {
            return;
        }

        BlockEntity blockEntity = player.level().getBlockEntity(payload.blockPos());
        if (blockEntity instanceof SubsidyMachineBlockEntity subsidyMachineBlockEntity) {
            subsidyMachineBlockEntity.setData(payload.subsidyAmount(), payload.cooldown());
            subsidyMachineBlockEntity.setChanged();
        }
    }

    public static boolean canConfigure(ServerPlayer player) {
        if (player.isCreative() || player.isSpectator()) {
            return true;
        }

        Item brush = Items.BRUSH.get();
        return player.getMainHandItem().is(brush) || player.getOffhandItem().is(brush);
    }
}
