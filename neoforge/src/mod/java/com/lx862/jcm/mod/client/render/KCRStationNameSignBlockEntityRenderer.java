package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.KCRStationNameSignBlock;
import com.lx862.jcm.mod.block.entity.KCRStationNameSignBlockEntity;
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
public final class KCRStationNameSignBlockEntityRenderer implements BlockEntityRenderer<KCRStationNameSignBlockEntity> {
    private final Font font;

    public KCRStationNameSignBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(KCRStationNameSignBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (com.lx862.jcm.mod.config.JCMClientConfig.INSTANCE.disableRendering.value()) return;
        String stationName = resolveNearestStationName(blockEntity.getBlockPos());
        if (stationName == null) {
            stationName = "Untitled";
        }

        BlockState state = blockEntity.getBlockState();
        float yRot = state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).toYRot()
                : 0.0F;
        double lateralOffset = KCRStationNameSignBlock.exitOnLeft(state) ? -0.225D : 0.225D;
        int color = blockEntity.isStationColored() ? 0xFFB9E16A : 0xFFEEEEEE;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot + 180.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        for (int i = 0; i < 2; i++) {
            poseStack.pushPose();
            poseStack.translate(lateralOffset, -0.05D, i == 0 ? -0.175D : 0.175D);
            if (i == 1) {
                poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
            }
            poseStack.scale(0.021F, 0.021F, 0.021F);
            float x = -font.width(stationName) / 2.0F;
            font.drawInBatch(Component.literal(stationName).getVisualOrderText(), x, 0, color, false, poseStack.last().pose(), bufferSource, Font.DisplayMode.SEE_THROUGH, 0, LightTexture.FULL_BRIGHT);
            poseStack.popPose();
        }
        poseStack.popPose();
    }

    private static String resolveNearestStationName(net.minecraft.core.BlockPos blockPos) {
        return PidsPlatformResolver.getNearestStationName(blockPos);
    }
}
