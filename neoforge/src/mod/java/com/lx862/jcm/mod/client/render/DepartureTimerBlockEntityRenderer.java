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
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.core.operation.ArrivalResponse;
import org.mtr.data.ArrivalsCacheClient;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;

public final class DepartureTimerBlockEntityRenderer implements BlockEntityRenderer<DepartureTimerBlockEntity> {
    private final Font font;

    public DepartureTimerBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
        this.font = context.getFont();
    }

    @Override
    public void render(DepartureTimerBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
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
        poseStack.mulPose(Axis.YP.rotationDegrees(-yRot));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.translate(-0.32D, -0.05D, -0.255D);
        poseStack.scale(0.02F, 0.02F, 0.02F);
        font.drawInBatch(Component.literal(timerText).getVisualOrderText(), 0, 0, 0xFFEE2233, false, poseStack.last().pose(), bufferSource, Font.DisplayMode.SEE_THROUGH, 0, LightTexture.FULL_BRIGHT);
        poseStack.popPose();
    }
}
