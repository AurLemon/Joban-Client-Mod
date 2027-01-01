package com.lx862.jcm.mixin.compat;

import com.lx862.jcm.mod.util.LegacyBlockIdMigration;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.ai.village.poi.PoiManager;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.ProtoChunk;
import net.minecraft.world.level.chunk.storage.ChunkSerializer;
import net.minecraft.world.level.chunk.storage.RegionStorageInfo;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = ChunkSerializer.class, remap = false)
abstract class ChunkSerializerMixin {
    @Inject(method = "read", at = @At("HEAD"))
    private static void jsblock$readPalette(ServerLevel level, PoiManager poi, RegionStorageInfo storage,
                                            ChunkPos pos, CompoundTag chunk, CallbackInfoReturnable<ProtoChunk> callback) {
        ListTag sections = chunk.getList("sections", Tag.TAG_COMPOUND);
        for (int sectionIndex = 0; sectionIndex < sections.size(); sectionIndex++) {
            CompoundTag section = sections.getCompound(sectionIndex);
            if (!section.contains("block_states", Tag.TAG_COMPOUND)) continue;
            ListTag palette = section.getCompound("block_states").getList("palette", Tag.TAG_COMPOUND);
            for (int i = 0; i < palette.size(); i++) {
                CompoundTag entry = palette.getCompound(i);
                CompoundTag normalized = LegacyBlockIdMigration.normalizeState(entry);
                if (entry != normalized) palette.set(i, normalized);
            }
        }
    }
}
