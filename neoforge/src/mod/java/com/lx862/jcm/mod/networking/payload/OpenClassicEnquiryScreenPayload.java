package com.lx862.jcm.mod.networking.payload;

import com.lx862.jcm.mod.Constants;
import com.lx862.jcm.mod.data.TransactionEntry;
import io.netty.buffer.ByteBuf;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record OpenClassicEnquiryScreenPayload(BlockPos blockPos, List<TransactionEntry> entries, int remainingBalance) implements CustomPacketPayload {
    public static final Type<OpenClassicEnquiryScreenPayload> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(Constants.MOD_ID, "open_classic_enquiry_screen"));
    public static final StreamCodec<RegistryFriendlyByteBuf, OpenClassicEnquiryScreenPayload> STREAM_CODEC =
            StreamCodec.ofMember(OpenClassicEnquiryScreenPayload::write, OpenClassicEnquiryScreenPayload::read);

    public OpenClassicEnquiryScreenPayload {
        entries = List.copyOf(entries);
    }

    @Override
    public Type<OpenClassicEnquiryScreenPayload> type() {
        return TYPE;
    }

    private void write(RegistryFriendlyByteBuf buffer) {
        buffer.writeBlockPos(blockPos);
        buffer.writeVarInt(remainingBalance);
        buffer.writeVarInt(entries.size());
        for (TransactionEntry entry : entries) {
            buffer.writeUtf(entry.source());
            buffer.writeLong(entry.amount());
            buffer.writeLong(entry.time());
        }
    }

    private static OpenClassicEnquiryScreenPayload read(RegistryFriendlyByteBuf buffer) {
        BlockPos blockPos = buffer.readBlockPos();
        int remainingBalance = buffer.readVarInt();
        int size = PayloadCounts.read(buffer);
        List<TransactionEntry> entries = new ArrayList<>(size);
        for (int i = 0; i < size; i++) {
            entries.add(new TransactionEntry(buffer.readUtf(), buffer.readLong(), buffer.readLong()));
        }
        return new OpenClassicEnquiryScreenPayload(blockPos, entries, remainingBalance);
    }
}
