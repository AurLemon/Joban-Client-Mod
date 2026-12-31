package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.blockentity.FareSaverBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.block.IBlock;

public final class FareSaverBlockEntityRenderer implements BlockEntityRenderer<FareSaverBlockEntity> {
    private static final int TEXT_TILT_ANGLE = -10;
    private final Font font;

    public FareSaverBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(FareSaverBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (com.lx862.jcm.mod.config.JCMClientConfig.INSTANCE.disableRendering.value()) return;
        BlockState state = blockEntity.getBlockState();
        if (state.hasProperty(IBlock.THIRD) && state.getValue(IBlock.THIRD) != IBlock.EnumThird.UPPER) {
            return;
        }

        float yRot = state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).toYRot()
                : 0.0F;
        String text = blockEntity.getPrefix() + blockEntity.getDiscount();

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.mulPose(Axis.ZP.rotationDegrees(TEXT_TILT_ANGLE));
        poseStack.translate(0.36D, 0.875D, -0.57D);
        poseStack.scale(0.011F, 0.011F, 0.011F);
        float x = -font.width(text) / 2.0F;
        font.drawInBatch(Component.literal(text).getVisualOrderText(), x, 0, 0xFFFFFFFF, false, poseStack.last().pose(), bufferSource, Font.DisplayMode.SEE_THROUGH, 0, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }
}
