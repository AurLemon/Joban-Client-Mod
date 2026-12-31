package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.blockentity.ButterflyLightBlockEntity;
import com.lx862.jcm.mod.util.PidsPlatformResolver;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.core.operation.ArrivalResponse;
import org.mtr.data.ArrivalsCacheClient;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;

public final class ButterflyLightBlockEntityRenderer implements BlockEntityRenderer<ButterflyLightBlockEntity> {
    private static final ResourceLocation TEXTURE = ResourceLocation.parse("jsblock:textures/block/butterfly_light_dotmatrix.png");

    public ButterflyLightBlockEntityRenderer(BlockEntityRendererProvider.Context context) {
    }

    @Override
    public void render(ButterflyLightBlockEntity blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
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

        long secondsLeft = ArrivalTimeSupport.secondsUntil(
                arrival.getDeparture(),
                millisOffset,
                nowMillis);
        if (secondsLeft > blockEntity.getStartBlinkingSeconds()) {
            return;
        }
        if (blockEntity.getLevel() != null && blockEntity.getLevel().getGameTime() % 40L <= 20L) {
            return;
        }

        BlockState state = blockEntity.getBlockState();
        Direction facing = state.hasProperty(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                ? state.getValue(net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING)
                : Direction.NORTH;

        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.scale(1 / 16F, 1 / 16F, 1 / 16F);
        poseStack.mulPose(Axis.YP.rotationDegrees(-facing.toYRot()));
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.translate(-8.0D, 3.0D, -2.05D);

        var consumer = bufferSource.getBuffer(RenderType.beaconBeam(TEXTURE, true));
        var matrix = poseStack.last().pose();
        addQuad(consumer, matrix, 2, 0, 14, 5, 4.0F);
        poseStack.popPose();
    }

    private static void addQuad(com.mojang.blaze3d.vertex.VertexConsumer consumer, org.joml.Matrix4f matrix, float x1, float y1, float x2, float y2, float z) {
        consumer.addVertex(matrix, x1, y1, z).setUv(0, 0).setColor(255, 255, 255, 255).setLight(LightTexture.FULL_BRIGHT).setOverlay(OverlayTexture.NO_OVERLAY).setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, x1, y2, z).setUv(0, 1).setColor(255, 255, 255, 255).setLight(LightTexture.FULL_BRIGHT).setOverlay(OverlayTexture.NO_OVERLAY).setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, x2, y2, z).setUv(1, 1).setColor(255, 255, 255, 255).setLight(LightTexture.FULL_BRIGHT).setOverlay(OverlayTexture.NO_OVERLAY).setNormal(0.0F, 0.0F, 1.0F);
        consumer.addVertex(matrix, x2, y1, z).setUv(1, 0).setColor(255, 255, 255, 255).setLight(LightTexture.FULL_BRIGHT).setOverlay(OverlayTexture.NO_OVERLAY).setNormal(0.0F, 0.0F, 1.0F);
    }
}
