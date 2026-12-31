package com.lx862.jcm.mod.networking;

import com.lx862.jcm.mod.block.JCMPIDSBlock;
import com.lx862.jcm.mod.block.entity.PIDSBlockEntity;
import com.lx862.jcm.mod.networking.payload.PidsSavePayload;
import com.lx862.jcm.mod.util.PidsPresetResolver;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongAVLTreeSet;

public final class PidsPayloadHandler {
    private PidsPayloadHandler() {
    }

    public static void handleSave(PidsSavePayload payload, net.neoforged.neoforge.network.handling.IPayloadContext context) {
        Player contextPlayer = context.player();
        if (!(contextPlayer instanceof ServerPlayer player)) {
            return;
        }

        if (!SubsidyMachinePayloadHandler.canConfigure(player, payload.blockPos())) {
            return;
        }

        BlockState state = player.level().getBlockState(payload.blockPos());
        if (!(state.getBlock() instanceof JCMPIDSBlock)) {
            return;
        }

        BlockPos otherPos = payload.blockPos().relative(state.getValue(JCMPIDSBlock.FACING));
        if (!player.level().hasChunkAt(otherPos)) return;
        BlockState otherState = player.level().getBlockState(otherPos);
        boolean paired = otherState.is(state.getBlock())
                && otherState.getValue(JCMPIDSBlock.FACING) == state.getValue(JCMPIDSBlock.FACING).getOpposite();
        if (paired && !player.serverLevel().mayInteract(player, otherPos)) return;

        LongAVLTreeSet platformIds = new LongAVLTreeSet(payload.platformIds());
        update(player, payload.blockPos(), payload.customMessages(), payload.rowHidden(), payload.hidePlatformNumber(), payload.presetId(), platformIds);
        if (paired) {
            update(player, otherPos, payload.customMessages(), payload.rowHidden(), payload.hidePlatformNumber(), payload.presetId(), platformIds);
        }
    }

    private static void update(
            ServerPlayer player,
            BlockPos pos,
            String[] customMessages,
            boolean[] rowHidden,
            boolean hidePlatformNumber,
            String presetId,
            LongAVLTreeSet platformIds) {
        BlockEntity blockEntity = player.level().getBlockEntity(pos);
        if (blockEntity instanceof PIDSBlockEntity pidsBlockEntity
                && customMessages.length == pidsBlockEntity.getRowAmount() && rowHidden.length == customMessages.length) {
            String resolvedPresetId = PidsPresetResolver.forStorage(
                    pidsBlockEntity.getPIDSType(),
                    presetId,
                    pidsBlockEntity.getDefaultPresetId(),
                    player.server.getResourceManager());
            pidsBlockEntity.setData(customMessages, new LongAVLTreeSet(platformIds), rowHidden, hidePlatformNumber, resolvedPresetId);
        }
    }
}
