package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.entity.DepartureTimerBlockEntity;
import com.lx862.jcm.mod.util.PidsPlatformResolver;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.core.operation.ArrivalResponse;
import org.mtr.data.ArrivalsCacheClient;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;

public final class DepartureTimerBlockEntityRenderer implements BlockEntityRenderer<DepartureTimerBlockEntity> {
    private static final ResourceLocation DEPARTURE_TIMER_FONT = ResourceLocation.parse("jsblock:deptimer");
    private final Font font;

    public DepartureTimerBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(DepartureTimerBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (com.lx862.jcm.mod.config.JCMClientConfig.INSTANCE.disableRendering.value()) return;
        LongArrayList platformIds = new LongArrayList();
        PidsPlatformResolver.findNearbyPlatforms(blockEntity.getBlockPos()).forEach((long value) -> platformIds.add(value));
        if (platformIds.isEmpty()) {
            return;
        }

        ArrivalResponse arrival = ArrivalsCacheClient.INSTANCE.requestArrivals(platformIds).stream().findFirst().orElse(null);
        if (arrival == null) {
            return;
        }

        long millisOffset = ArrivalsCacheClient.INSTANCE.getMillisOffset();
        long nowMillis = System.currentTimeMillis();
        if (!ArrivalTimeSupport.hasReached(arrival.getArrival(), millisOffset, nowMillis)) {
            return;
        }

        long remainingSeconds = ArrivalTimeSupport.secondsUntil(
                arrival.getDeparture(),
                millisOffset,
                nowMillis);
        String timerText = String.format("%d:%02d", (remainingSeconds / 60L) % 10L, remainingSeconds % 60L);
        BlockState state = blockEntity.getBlockState();
        float yRot = state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING).toYRot()
                : 0.0F;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.scale(0.018F, 0.018F, 0.018F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.translate(-12.5D, -2.0D, -4.1D);
        Component component = Component.literal(timerText).setStyle(Style.EMPTY.withFont(DEPARTURE_TIMER_FONT));
        font.drawInBatch(component.getVisualOrderText(), 0, 0, 0xFFEE2233, false, poseStack.last().pose(), bufferSource, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }
}
