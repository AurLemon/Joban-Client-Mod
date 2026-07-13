package com.lx862.jcm.mod.block.behavior;

import com.lx862.jcm.mod.data.EnquiryScreenType;
import com.lx862.jcm.mod.data.TransactionEntry;
import com.lx862.jcm.mod.data.TransactionHistoryManager;
import com.lx862.jcm.mod.networking.payload.OpenClassicEnquiryScreenPayload;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundSource;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;
import org.mtr.data.TicketSystem;
import org.mtr.registry.SoundEvents;

public interface EnquiryMachineBehavior {
    default void enquiry(EnquiryScreenType type, Level level, BlockPos pos, Player player) {
        level.playSound(null, player.blockPosition(), SoundEvents.TICKET_PROCESSOR_ENTRY.get(), SoundSource.BLOCKS, 1, 1);

        if (type == EnquiryScreenType.NONE) {
            int balance = TicketSystem.getBalance(level, player);
            player.displayClientMessage(Component.translatable("gui.mtr.balance", String.valueOf(balance)), true);
            return;
        }

        if (player instanceof ServerPlayer serverPlayer) {
            List<TransactionEntry> entries = TransactionHistoryManager.getLogs(serverPlayer);
            PacketDistributor.sendToPlayer(serverPlayer, new OpenClassicEnquiryScreenPayload(pos, entries, TicketSystem.getBalance(level, player)));
        }
    }

    default boolean useEnquiry(EnquiryScreenType type, BlockState state, Level level, BlockPos pos, Player player) {
        if (!level.isClientSide()) {
            enquiry(type, level, pos, player);
        }
        return true;
    }
}
