package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.entity.PIDSProjectorBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.phys.AABB;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;

public final class PidsProjectorBlockEntityRenderer extends PidsBlockEntityRenderer<PIDSProjectorBlockEntity> {
    public PidsProjectorBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        super(context, 136, 76);
    }

    @Override
    protected Direction getFacing(BlockState state) {
        return state.getValue(BlockStateProperties.HORIZONTAL_FACING);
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
    protected void renderGuides(PIDSProjectorBlockEntity entity, PoseStack.Pose pose, MultiBufferSource buffers,
                                Matrix4f face, float width, float height) {
        var player = Minecraft.getInstance().player;
        if (player == null || !player.isHolding(org.mtr.registry.Items.BRUSH.get())) return;

        // Match the actual projected corners, including the player's local calibration.
        VertexConsumer lines = buffers.getBuffer(RenderType.lines());
        Vector3f origin = new Vector3f(0.5F);
        boolean showRays = entity.getRotateX() == 0 && entity.getRotateY() == 0 && entity.getRotateZ() == 0;
        Vector3f previous = face.transformPosition(0, height, 0, new Vector3f());
        for (int i = 0; i < 4; i++) {
            Vector3f corner = face.transformPosition(i == 1 || i == 2 ? width : 0, i >= 2 ? height : 0, 0, new Vector3f());
            drawGuide(lines, pose, previous, corner);
            if (showRays) drawGuide(lines, pose, origin, corner);
            previous = corner;
        }
    }

    private static void drawGuide(VertexConsumer lines, PoseStack.Pose pose, Vector3f start, Vector3f end) {
        Vector3f direction = end.sub(start, new Vector3f());
        if (direction.lengthSquared() == 0 || !Float.isFinite(direction.lengthSquared())) return;
        direction.normalize();
        lines.addVertex(pose, start).setColor(255, 0, 0, 255).setNormal(pose, direction.x, direction.y, direction.z);
        lines.addVertex(pose, end).setColor(255, 0, 0, 255).setNormal(pose, direction.x, direction.y, direction.z);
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
