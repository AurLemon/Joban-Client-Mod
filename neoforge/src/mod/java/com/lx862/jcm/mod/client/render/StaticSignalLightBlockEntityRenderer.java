package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.entity.StaticSignalLightBlockEntity;
import com.lx862.jcm.mod.config.JCMClientConfig;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.mtr.block.BlockSignalBase;
import org.mtr.client.IDrawing;
import org.mtr.render.MoreRenderLayers;

public final class StaticSignalLightBlockEntityRenderer implements BlockEntityRenderer<StaticSignalLightBlockEntity> {
    private static final ResourceLocation WHITE = ResourceLocation.fromNamespaceAndPath("mtr", "textures/block/white.png");

    public StaticSignalLightBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(StaticSignalLightBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (JCMClientConfig.INSTANCE.disableRendering.value()) return;
        BlockState state = blockEntity.getBlockState();
        var signal = blockEntity.getSignalType();
        float y = signal.top() ? 0.4375F : 0.0625F;
        poseStack.pushPose();
        poseStack.translate(0.5D, 0, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-BlockSignalBase.getAngle(state)));
        IDrawing.drawTexture(poseStack, bufferSource.getBuffer(MoreRenderLayers.getLight(WHITE, false)),
                -0.125F, y, -0.19375F, 0.125F, y + 0.25F, -0.19375F,
                state.getValue(BlockStateProperties.HORIZONTAL_FACING).getOpposite(), signal.color(), LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }
}
