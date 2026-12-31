package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.SignalLightBlock;
import com.lx862.jcm.mod.block.entity.StaticSignalLightBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.world.level.block.state.BlockState;
import org.joml.Matrix4f;

public final class StaticSignalLightBlockEntityRenderer implements BlockEntityRenderer<StaticSignalLightBlockEntity> {
    public StaticSignalLightBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(StaticSignalLightBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (com.lx862.jcm.mod.config.JCMClientConfig.INSTANCE.disableRendering.value()) return;
        BlockState state = blockEntity.getBlockState();
        if (!state.hasProperty(SignalLightBlock.FACING)) {
            return;
        }

        float angle = state.getValue(SignalLightBlock.FACING).toYRot()
                + (state.getValue(SignalLightBlock.IS_22_5) ? 22.5F : 0.0F)
                + (state.getValue(SignalLightBlock.IS_45) ? 45.0F : 0.0F);
        StaticSignalLightBlockEntity.SignalType signalType = blockEntity.getSignalType();
        float y = signalType.top() ? 0.4375F : 0.0625F;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.0D, 0.5D);
        poseStack.mulPose(com.mojang.math.Axis.YP.rotationDegrees(-angle));
        drawLightQuad(poseStack.last().pose(), bufferSource, y, signalType.color());
        poseStack.popPose();
    }

    private static void drawLightQuad(Matrix4f matrix, MultiBufferSource bufferSource, float y, int color) {
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.guiOverlay());
        float x1 = -0.125F;
        float x2 = 0.125F;
        float z = -0.19375F;
        float y2 = y + 0.25F;
        int red = (color >> 16) & 0xFF;
        int green = (color >> 8) & 0xFF;
        int blue = color & 0xFF;
        consumer.addVertex(matrix, x1, y, z).setColor(red, green, blue, 255).setLight(LightTexture.FULL_BRIGHT);
        consumer.addVertex(matrix, x1, y2, z).setColor(red, green, blue, 255).setLight(LightTexture.FULL_BRIGHT);
        consumer.addVertex(matrix, x2, y2, z).setColor(red, green, blue, 255).setLight(LightTexture.FULL_BRIGHT);
        consumer.addVertex(matrix, x2, y, z).setColor(red, green, blue, 255).setLight(LightTexture.FULL_BRIGHT);
    }
}
