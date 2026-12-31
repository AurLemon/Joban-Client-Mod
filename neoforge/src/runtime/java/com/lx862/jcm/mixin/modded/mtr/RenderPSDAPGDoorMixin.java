package com.lx862.jcm.mixin.modded.mtr;

import com.lx862.jcm.mod.block.entity.APGDoorDRLBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.MultiBufferSource;
import org.mtr.block.BlockPSDAPGDoorBase;
import org.mtr.render.RenderPSDAPGDoor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(value = RenderPSDAPGDoor.class, remap = false)
abstract class RenderPSDAPGDoorMixin {
    // Type 2 already provides the moving halves, fixed indicator and lock overlay.
    @ModifyConstant(method = "render(Lorg/mtr/block/BlockPSDAPGDoorBase$BlockEntityBase;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/player/LocalPlayer;FII)V",
            constant = @Constant(stringValue = "mtr:textures/block/apg_door_%s_%s.png"), require = 1)
    private String jcmDoorTexture(String original, BlockPSDAPGDoorBase.BlockEntityBase entity, PoseStack pose,
            MultiBufferSource buffers, ClientLevel level, LocalPlayer player, float partialTick, int light, int overlay) {
        return entity instanceof APGDoorDRLBlockEntity
                ? "jsblock:textures/block/psdapg/drlapg/apg_door_%s_%s.png" : original;
    }
}
