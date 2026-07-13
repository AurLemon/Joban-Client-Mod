package com.lx862.jcm.mixin.compat;

import com.lx862.jcm.mod.util.LegacyBlockIdMigration;
import com.mojang.brigadier.StringReader;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import net.minecraft.commands.arguments.blocks.BlockStateParser;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BlockStateParser.class)
public class BlockStateParserMixin {

    @Redirect(
            method = "readBlock",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/resources/ResourceLocation;read(Lcom/mojang/brigadier/StringReader;)Lnet/minecraft/resources/ResourceLocation;"),
            remap = false)
    private ResourceLocation jsblock$migrateLegacyBlockIdCommandInput(StringReader reader) throws CommandSyntaxException {
        return LegacyBlockIdMigration.getMigrationId(ResourceLocation.read(reader));
    }
}
