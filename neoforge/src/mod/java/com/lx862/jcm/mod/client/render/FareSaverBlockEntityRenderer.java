package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.FareSaverBlock;
import com.lx862.jcm.mod.blockentity.FareSaverBlockEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

public final class FareSaverBlockEntityRenderer implements BlockEntityRenderer<FareSaverBlockEntity> {
    private static final Style DISPLAY_FONT = Style.EMPTY
            .withFont(ResourceLocation.fromNamespaceAndPath("mtr", "mtr"));
    private final Font font;

    public FareSaverBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public AABB getRenderBoundingBox(FareSaverBlockEntity blockEntity) {
        return new AABB(blockEntity.getBlockPos()).expandTowards(0, 2, 0);
    }

    @Override
    public void render(FareSaverBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (com.lx862.jcm.mod.config.JCMClientConfig.INSTANCE.disableRendering.value()) return;
        BlockState state = blockEntity.getBlockState();
        if (!FareSaverBlock.isLower(state)) {
            return;
        }

        float yRot = state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).toYRot()
                : 0.0F;
        Component text = Component.literal(blockEntity.getPrefix() + blockEntity.getDiscount()).setStyle(DISPLAY_FONT);

        poseStack.pushPose();
        // The lower entity owns the display on the upper model's south face (z = 9.6/16).
        poseStack.translate(0.5D, 2.5D, 0.5D);
        poseStack.scale(0.011F, 0.011F, 0.011F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
        poseStack.mulPose(Axis.ZP.rotationDegrees(170));
        poseStack.translate(5.8D, 14, -9.15D);
        int width = font.width(text);
        if (width > 12) {
            float scale = 12F / width;
            poseStack.translate(0, 3, 0);
            poseStack.scale(scale, scale, scale);
            poseStack.translate(0, -3, 0);
        }
        font.drawInBatch(text.getVisualOrderText(), -width / 2F, 0, 0xFFFFFFFF, false, poseStack.last().pose(),
                bufferSource, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }
}
