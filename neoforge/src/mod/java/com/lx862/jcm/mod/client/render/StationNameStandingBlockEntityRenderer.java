package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.entity.StationNameStandingBlockEntity;
import com.lx862.jcm.mod.util.PidsPlatformResolver;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
public final class StationNameStandingBlockEntityRenderer implements BlockEntityRenderer<StationNameStandingBlockEntity> {
    private final Font font;

    public StationNameStandingBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(StationNameStandingBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (com.lx862.jcm.mod.config.JCMClientConfig.INSTANCE.disableRendering.value()) return;
        String stationName = resolveNearestStationName(blockEntity.getBlockPos());
        if (stationName == null) {
            stationName = "Untitled";
        }

        BlockState state = blockEntity.getBlockState();
        float yRot = state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).toYRot()
                : 0.0F;

        poseStack.pushPose();
        poseStack.translate(0.5D, 1.4D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
        poseStack.scale(0.02F, 0.02F, 0.02F);
        for (int i = 0; i < 2; i++) {
            poseStack.pushPose();
            if (i == 1) {
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            }
            poseStack.translate(0.0D, 0.0D, -12.0D);
            float x = -font.width(stationName) / 2.0F;
            font.drawInBatch(Component.literal(stationName).getVisualOrderText(), x, 0, 0xFFF5F5F5, false, poseStack.last().pose(), bufferSource, Font.DisplayMode.SEE_THROUGH, 0, LightTexture.FULL_BRIGHT);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static String resolveNearestStationName(net.minecraft.core.BlockPos blockPos) {
        return PidsPlatformResolver.getNearestStationName(blockPos);
    }
}
