package com.lx862.jcm.mixin.compat;

import com.lx862.jcm.mod.util.LegacyBlockIdMigration;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(value = NbtUtils.class, remap = false)
abstract class NbtUtilsMixin {
    @ModifyVariable(method = "readBlockState", at = @At("HEAD"), ordinal = 0, argsOnly = true)
    private static CompoundTag jsblock$readStructureState(CompoundTag state) {
        return LegacyBlockIdMigration.normalizeState(state);
    }
}
