package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.entity.PIDSProjectorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public final class PidsProjectorBlockEntityRenderer extends PidsBlockEntityRenderer<PIDSProjectorBlockEntity> {
    public PidsProjectorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context, 136, 76);
    }

    @Override
    protected Direction getFacing(BlockState state) {
        // Projectors have no FACING property. Their saved rotations drive the screen.
        return Direction.NORTH;
    }

    @Override
    public AABB getRenderBoundingBox(PIDSProjectorBlockEntity blockEntity) {
        return AABB.INFINITE;
    }

    @Override
    protected void applyAdditionalTransforms(PIDSProjectorBlockEntity blockEntity, PoseStack poseStack) {
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F));
        poseStack.translate(-0.5D + blockEntity.getOffsetX(), -0.5D - blockEntity.getOffsetY(), 0.5D + blockEntity.getOffsetZ());
        poseStack.mulPose(Axis.XP.rotationDegrees((float) blockEntity.getRotateX()));
        poseStack.mulPose(Axis.YP.rotationDegrees((float) blockEntity.getRotateY()));
        poseStack.mulPose(Axis.ZP.rotationDegrees((float) blockEntity.getRotateZ()));
        poseStack.scale(1.26315F, 1.26315F, 1.26315F);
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
