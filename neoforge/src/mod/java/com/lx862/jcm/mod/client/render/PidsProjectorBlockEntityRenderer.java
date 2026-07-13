package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.entity.PIDSProjectorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public final class PidsProjectorBlockEntityRenderer extends PidsBlockEntityRenderer<PIDSProjectorBlockEntity> {
    public PidsProjectorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context, 136, 76, 0.01F, -0.21F, -0.14F, -0.128F, 0.0F);
    }

    @Override
    protected void applyAdditionalTransforms(PIDSProjectorBlockEntity blockEntity, PoseStack poseStack) {
        poseStack.translate(-blockEntity.getOffsetX(), blockEntity.getOffsetY(), -blockEntity.getOffsetZ());
        poseStack.mulPose(Axis.XP.rotationDegrees((float) blockEntity.getRotateX()));
        poseStack.mulPose(Axis.YP.rotationDegrees((float) blockEntity.getRotateY()));
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) blockEntity.getRotateZ()));
        float scale = (float) blockEntity.getScale();
        poseStack.scale(scale, scale, scale);
    }

    @Override
    public boolean shouldRenderOffScreen(PIDSProjectorBlockEntity blockEntity) {
        return true;
    }

    @Override
    public int getViewDistance() {
        return 256;
    }
}
