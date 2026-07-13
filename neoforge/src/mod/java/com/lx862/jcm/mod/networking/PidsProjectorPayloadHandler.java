package com.lx862.jcm.mod.networking;

import com.lx862.jcm.mod.block.PIDSProjectorBlock;
import com.lx862.jcm.mod.block.entity.PIDSProjectorBlockEntity;
import com.lx862.jcm.mod.networking.payload.PidsProjectorSavePayload;
import com.lx862.jcm.mod.util.PidsPresetResolver;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;

public final class PidsProjectorPayloadHandler {
    private PidsProjectorPayloadHandler() {
    }

    public static void handleSave(PidsProjectorSavePayload payload, net.neoforged.neoforge.network.handling.IPayloadContext context) {
        Player contextPlayer = context.player();
        if (!(contextPlayer instanceof ServerPlayer player)) {
            return;
        }
        if (!SubsidyMachinePayloadHandler.canConfigure(player)) {
            return;
        }

        BlockState state = player.level().getBlockState(payload.blockPos());
        if (!(state.getBlock() instanceof PIDSProjectorBlock)) {
            return;
        }

        BlockEntity blockEntity = player.level().getBlockEntity(payload.blockPos());
        if (blockEntity instanceof PIDSProjectorBlockEntity projectorBlockEntity) {
            String resolvedPresetId = PidsPresetResolver.resolvePresetId(
                    projectorBlockEntity.getPIDSType(),
                    payload.presetId(),
                    projectorBlockEntity.getDefaultPresetId(),
                    player.server.getResourceManager());
            projectorBlockEntity.setProjectorData(
                    payload.customMessages(),
                    new LongAVLTreeSet(payload.platformIds()),
                    payload.rowHidden(),
                    payload.hidePlatformNumber(),
                    resolvedPresetId,
                    payload.offsetX(),
                    payload.offsetY(),
                    payload.offsetZ(),
                    payload.rotateX(),
                    payload.rotateY(),
                    payload.rotateZ(),
                    payload.scale());
            projectorBlockEntity.setChanged();
        }
    }
}
