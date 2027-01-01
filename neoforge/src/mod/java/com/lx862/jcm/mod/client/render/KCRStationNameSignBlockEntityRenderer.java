package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.KCRStationNameSignBlock;
import com.lx862.jcm.mod.block.entity.KCRStationNameSignBlockEntity;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import org.mtr.MTRClient;
import org.mtr.data.IGui;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class KCRStationNameSignBlockEntityRenderer implements BlockEntityRenderer<KCRStationNameSignBlockEntity> {
    private static final Style SIGN_FONT = Style.EMPTY.withFont(ResourceLocation.fromNamespaceAndPath("jsblock", "kcr_sign"));
    private final Font font;

    public KCRStationNameSignBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public AABB getRenderBoundingBox(KCRStationNameSignBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).inflate(0.6, 0, 0.6);
    }

    @Override
    public void render(KCRStationNameSignBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (com.lx862.jcm.mod.config.JCMClientConfig.INSTANCE.disableRendering.value()) return;
        var station = MTRClient.findStation(blockEntity.getBlockPos());
        String[] names = IGui.textOrUntitled(station == null ? "" : station.getName()).split("[|]");
        Component[] lines = new Component[names.length];
        int[] factors = new int[names.length];
        int width = 1;
        int height = 0;
        for (int i = 0; i < names.length; i++) {
            lines[i] = Component.literal(names[i]).setStyle(SIGN_FONT);
            factors[i] = IGui.isCjk(names[i]) ? 2 : 1;
            width = Math.max(width, font.width(lines[i]) * factors[i]);
            height += IGui.LINE_HEIGHT * factors[i];
        }
        if (height == 0) return;
        float scaleY = 0.021F * Math.min(1, 32F / height);
        float scaleX = Math.min(scaleY, 1.26F / width);

        BlockState state = blockEntity.getBlockState();
        float yRot = state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).toYRot()
                : 0.0F;
        double lateralOffset = KCRStationNameSignBlock.exitOnLeft(state) ? -0.225D : 0.225D;
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.55D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - yRot));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180));
        for (int i = 0; i < 2; i++) {
            poseStack.pushPose();
            poseStack.translate(lateralOffset, 0, (i == 0 ? -2.55D : 2.55D) / 16);
            if (i == 1) {
                poseStack.mulPose(Axis.YP.rotationDegrees(180));
            }
            poseStack.scale(scaleX, scaleY, scaleY);
            float y = -height / 2F;
            for (int line = 0; line < lines.length; line++) {
                poseStack.pushPose();
                poseStack.translate(0, y, 0);
                poseStack.scale(factors[line], factors[line], 1);
                font.drawInBatch(lines[line].getVisualOrderText(), -font.width(lines[line]) / 2F, 0, 0xFFEEEEEE,
                        false, poseStack.last().pose(), bufferSource, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
                poseStack.popPose();
                y += IGui.LINE_HEIGHT * factors[line];
            }
            poseStack.popPose();
        }
        poseStack.popPose();
    }
}
