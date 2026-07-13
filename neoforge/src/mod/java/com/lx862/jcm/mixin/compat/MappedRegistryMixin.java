package com.lx862.jcm.mixin.compat;

import com.lx862.jcm.mod.util.LegacyBlockIdMigration;
import net.minecraft.core.MappedRegistry;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(MappedRegistry.class)
public class MappedRegistryMixin {

    @ModifyVariable(
            method = {
                    "get(Lnet/minecraft/resources/ResourceLocation;)Ljava/lang/Object;",
                    "getHolder(Lnet/minecraft/resources/ResourceLocation;)Ljava/util/Optional;",
                    "containsKey(Lnet/minecraft/resources/ResourceLocation;)Z"
            },
            at = @At("HEAD"),
            remap = false,
            ordinal = 0,
            argsOnly = true)
    private ResourceLocation jsblock$migrateLegacyBlockIdLookup(@Nullable ResourceLocation id) {
        return LegacyBlockIdMigration.getMigrationId(id);
    }
}
