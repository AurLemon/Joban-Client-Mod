package com.lx862.jcm.mixin.modded.mtr;

import com.lx862.mtrscripting.core.primitive.ParsedScript;
import com.lx862.mtrscripting.core.primitive.ScriptInstance;
import com.lx862.mtrscripting.core.primitive.UniqueKey;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.mtrscripting.mod.impl.mtr.eyecandy.EyeCandyScriptContext;
import com.lx862.mtrscripting.mod.impl.mtr.eyecandy.EyeCandyScriptInstance;
import com.lx862.mtrscripting.mod.impl.mtr.eyecandy.EyecandyBlockEntityWrapper;
import com.lx862.mtrscripting.mod.resource.MTRContentResourceManager;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.mtr.block.BlockEyeCandy;
import org.mtr.render.RenderEyeCandy;
import org.mtr.render.StoredMatrixTransformations;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = RenderEyeCandy.class, remap = false)
public class RenderEyeCandyMixin {
    @Inject(method = "render(Lorg/mtr/block/BlockEyeCandy$EyeCandyBlockEntity;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;Lnet/minecraft/client/multiplayer/ClientLevel;Lnet/minecraft/client/player/LocalPlayer;FII)V", at = @At("TAIL"))
    private void jsblock$renderScript(
            BlockEyeCandy.EyeCandyBlockEntity blockEntity,
            PoseStack poseStack,
            net.minecraft.client.renderer.MultiBufferSource bufferSource,
            ClientLevel level,
            LocalPlayer player,
            float tickDelta,
            int light,
            int overlay,
            CallbackInfo ci
    ) {
        if (!MTRContentScripting.isReady()) {
            return;
        }

        ParsedScript script = MTRContentResourceManager.getEyecandyScript(blockEntity.getModelId());
        if (script == null) {
            return;
        }

        EyecandyBlockEntityWrapper blockEntityWrapper = new EyecandyBlockEntityWrapper(blockEntity);
        ScriptInstance<EyecandyBlockEntityWrapper> scriptInstance = MTRContentScripting.getScriptManager().getInstanceManager().getInstance(
                new UniqueKey("eyecandy", blockEntity.getModelId(), blockEntity.getBlockPos().getX(), blockEntity.getBlockPos().getY(), blockEntity.getBlockPos().getZ()),
                () -> new EyeCandyScriptInstance(new EyeCandyScriptContext(blockEntityWrapper), blockEntityWrapper, script)
        );
        if (!(scriptInstance instanceof EyeCandyScriptInstance eyeCandyScriptInstance)) {
            return;
        }

        EyeCandyScriptContext eyeCandyScriptContext = (EyeCandyScriptContext) scriptInstance.getContextObject();
        scriptInstance.setWrapperObject(blockEntityWrapper);
        scriptInstance.getScript().invokeRenderFunctions(scriptInstance, () -> {
            eyeCandyScriptInstance.updateRenderer(eyeCandyScriptContext.renderManager());
            eyeCandyScriptInstance.updateSound(eyeCandyScriptContext.soundManager());
            eyeCandyScriptContext.resetForNextRun();
        });

        BlockPos blockPos = blockEntity.getBlockPos();
        Direction facing = blockEntity.getBlockState().getValue(BlockStateProperties.HORIZONTAL_FACING);

        StoredMatrixTransformations storedMatrixTransformations = new StoredMatrixTransformations(
                0.5 + blockPos.getX(),
                blockPos.getY(),
                0.5 + blockPos.getZ()
        );
        storedMatrixTransformations.add(stack -> {
            stack.translate(blockEntity.getTranslateX(), blockEntity.getTranslateY(), blockEntity.getTranslateZ());
            stack.mulPose(Axis.YP.rotation((float) (-Math.toRadians(facing.toYRot()) + Math.PI)));
            stack.mulPose(Axis.XP.rotation(blockEntity.getRotateX() + (float) Math.PI));
            stack.mulPose(Axis.YP.rotation(blockEntity.getRotateY()));
            stack.mulPose(Axis.ZP.rotation(blockEntity.getRotateZ()));
        });

        eyeCandyScriptInstance.getRenderManager().invoke(level, storedMatrixTransformations, facing, light);
        eyeCandyScriptInstance.getSoundManager().invoke(level, blockEntityWrapper.pos());
    }
}
