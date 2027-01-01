package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.JCMPIDSBlock;
import com.lx862.jcm.mod.block.entity.PIDSBlockEntity;
import com.lx862.jcm.mod.client.screen.PidsPresetCatalog;
import com.lx862.jcm.mod.scripting.vehicle.PidsRuntimeTextResolver;
import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import com.lx862.jcm.mod.util.PidsPlatformResolver;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.mtr.core.data.Position;
import org.mtr.core.operation.ArrivalResponse;
import org.mtr.data.ArrivalsCacheClient;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.joml.Matrix4f;

public class PidsBlockEntityRenderer<T extends PIDSBlockEntity> implements BlockEntityRenderer<T> {
    private static final int SWITCH_LANG_DURATION = 60;
    private static final float PIDS_1A_TOP_PADDING = 5.0F;
    private static final float PIDS_1A_SIDE_PADDING = 3.0F;
    // JsonPIDSPreset and scripts/builtin/pids_1a.js use a 96 px/block canvas.
    private static final float PIXEL_SCALE = 1.0F / 96.0F;
    private static final float TEXT_DEPTH = -0.24F;
    private static final float ICON_DEPTH = -0.12F;
    // Actual colour-band boundaries in rv_default.png (256 x 128).
    private static final int[] RV_BANDS = {17, 43, 72, 102, 128};
    private static final float ARRIVAL_SCALE = 1.225F;
    private static final float PIDS_1A_SCALE = 1.725F;
    private static final ResourceLocation WEATHER_SUNNY_TEXTURE = ResourceLocation.parse("jsblock:textures/block/pids/weather_sunny.png");
    private static final ResourceLocation WEATHER_RAINY_TEXTURE = ResourceLocation.parse("jsblock:textures/block/pids/weather_rainy.png");
    private static final ResourceLocation WEATHER_THUNDER_TEXTURE = ResourceLocation.parse("jsblock:textures/block/pids/weather_thunder.png");
    private static final ResourceLocation PLATFORM_CIRCLE_TEXTURE = ResourceLocation.parse("jsblock:textures/block/pids/plat_circle.png");
    private static final ResourceLocation DEFAULT_FONT = ResourceLocation.parse("mtr:mtr");

    private final Font font;
    private final float displayWidth;
    private final float displayHeight;
    private ResourceLocation activeFont = DEFAULT_FONT;

    public PidsBlockEntityRenderer(BlockEntityRendererProvider.Context context, float displayWidth, float displayHeight) {
        this.font = context.getFont();
        this.displayWidth = displayWidth;
        this.displayHeight = displayHeight;
    }

    @Override
    public AABB getRenderBoundingBox(T blockEntity) {
        // The key half draws both blocks, including the sloping SIL enclosure.
        return new AABB(blockEntity.getBlockPos()).inflate(1.0);
    }

    protected Direction getFacing(BlockState state) {
        return state.getBlock() instanceof JCMPIDSBlock ? state.getValue(JCMPIDSBlock.FACING) : null;
    }

    @Override
    public void render(T blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (com.lx862.jcm.mod.config.JCMClientConfig.INSTANCE.disableRendering.value()) return;
        if (!blockEntity.isKeyBlock()) {
            return;
        }

        Direction facing = getFacing(blockEntity.getBlockState());
        if (facing == null) {
            return;
        }

        LayoutProfile profile = LayoutProfile.of(blockEntity);
        activeFont = profile.font();
        String[] customMessages = blockEntity.getCustomMessages();
        boolean[] rowHidden = blockEntity.getRowHidden();
        LongArrayList targetPlatforms = PidsPlatformResolver.resolvePlatformIds(blockEntity.getBlockPos(), blockEntity.getPlatformIds());
        ObjectArrayList<ArrivalResponse> arrivals = ArrivalsCacheClient.INSTANCE.requestArrivals(targetPlatforms);
        boolean mixedCarLength = hasMixedCarLengths(arrivals);

        renderDisplayFace(blockEntity, poseStack, bufferSource, facing, profile, customMessages, rowHidden, targetPlatforms, arrivals, mixedCarLength, packedLight, false);
        renderDisplayFace(blockEntity, poseStack, bufferSource, facing, profile, customMessages, rowHidden, targetPlatforms, arrivals, mixedCarLength, packedLight, true);
    }

    private void positionDisplay(PoseStack pose, boolean backFace, float top, float depth, float tilt) {
        pose.translate(displayWidth / (2 * 96.0F) - 0.5F, top, backFace ? depth : -depth);
        if (tilt != 0) pose.mulPose(Axis.XP.rotationDegrees(backFace ? tilt : -tilt));
    }

    private void renderDisplayFace(
            T blockEntity,
            PoseStack poseStack,
            MultiBufferSource bufferSource,
            Direction facing,
            LayoutProfile profile,
            String[] customMessages,
            boolean[] rowHidden,
            LongArrayList targetPlatforms,
            ObjectArrayList<ArrivalResponse> arrivals,
            boolean mixedCarLength,
            int packedLight,
            boolean backFace) {
        PoseStack local = new PoseStack();
        local.translate(0.5D, 0.5D, 0.5D);
        local.mulPose(Axis.YP.rotationDegrees(90.0F - facing.toYRot()));
        // Center the paired displays at the seam. Projectors use their own transform.
        switch (blockEntity.getPIDSType()) {
            case "pids_1a" -> positionDisplay(local, backFace, 0.155F, 0.130F, 0);
            case "lcd_pids" -> positionDisplay(local, backFace, 0.125F, 0.130F, 0);
            case "rv_pids" -> positionDisplay(local, backFace, 0.140F, 0.128F, 0);
            case "rv_pids_sil_1", "rv_pids_sil_2" -> positionDisplay(local, backFace, 0.155F, 0.650F, 22.5F);
        }
        local.mulPose(Axis.ZP.rotationDegrees(180.0F));
        applyAdditionalTransforms(blockEntity, local);
        local.scale(PIXEL_SCALE, PIXEL_SCALE, PIXEL_SCALE);
        if (backFace) {
            local.translate(displayWidth, 0.0F, 0.0F);
            local.mulPose(Axis.YP.rotationDegrees(180.0F));
        }

        // Faces have local outward normal -Z. Cull before submitting any no-cull
        // font or panel vertices, independent of the caller's camera matrix.
        Matrix4f face = local.last().pose();
        if (!face.isFinite()) return;
        if (!backFace) renderGuides(blockEntity, poseStack.last(), bufferSource, face, displayWidth, displayHeight);
        Vec3 camera = Minecraft.getInstance().gameRenderer.getMainCamera().getPosition();
        double dx = camera.x - blockEntity.getBlockPos().getX() - face.m30();
        double dy = camera.y - blockEntity.getBlockPos().getY() - face.m31();
        double dz = camera.z - blockEntity.getBlockPos().getZ() - face.m32();
        if (dx * face.m20() + dy * face.m21() + dz * face.m22() >= 0) {
            return;
        }
        Matrix4f matrix = new Matrix4f(poseStack.last().pose()).mul(face);
        if (profile.preset != null && profile.preset.scripted() && !profile.nativeMvpScriptRenderer
                && com.lx862.jcm.mod.scripting.pids.PIDSScripts.render(profile.preset, blockEntity, targetPlatforms,
                        arrivals, displayWidth, displayHeight, font, matrix, face, facing, bufferSource, packedLight)) return;
        drawPanel(bufferSource, matrix, profile);
        // Depth precision decreases quadratically with distance. Expand only the
        // foreground separation, never the panel or its footprint on the model.
        float depthScale = (float) Math.clamp((dx * dx + dy * dy + dz * dz) / 625.0, 1.0, 6.0);
        matrix.scale(1, 1, depthScale);
        drawHeader(bufferSource, matrix, blockEntity, profile);

        boolean pids1a = isPids1a(profile);
        int visibleRowCount = pids1a ? Math.min(Pids1aRuntimeLogic.MAX_ROWS, customMessages.length) : customMessages.length;
        float rowsTop = pids1a ? PIDS_1A_TOP_PADDING : profile.headerHeight + 4.0F;
        float uniformHeight = (displayHeight - rowsTop) / Math.max(1, visibleRowCount);
        boolean rvBands = visibleRowCount == 4 && profile.usesRvArtwork();

        int arrivalIndex = 0;
        for (int rowIndex = 0; rowIndex < visibleRowCount; rowIndex++) {
            float rowY = rvBands ? displayHeight * RV_BANDS[rowIndex] / 128 : rowsTop + rowIndex * uniformHeight;
            float rowHeight = rvBands ? displayHeight * RV_BANDS[rowIndex + 1] / 128 - rowY : uniformHeight;
            if (rvBands) {
                rowY += (rowHeight - ARRIVAL_SCALE * 9) / 2;
            }
            boolean hidden = profile.isPresetRowHidden(rowIndex) || (rowIndex < rowHidden.length && rowHidden[rowIndex]);
            String customMessage = rowIndex < customMessages.length ? PidsCustomMessageSupport.normalize(customMessages[rowIndex]) : "";
            ArrivalResponse arrival = hidden || arrivalIndex >= arrivals.size() ? null : arrivals.get(arrivalIndex);

            renderRow(bufferSource, matrix, blockEntity, profile, rowY, rowHeight, customMessage, arrival, mixedCarLength);
            if (consumesArrival(profile, hidden, customMessage, arrival)) {
                arrivalIndex++;
            }
        }
    }

    protected void renderGuides(T blockEntity, PoseStack.Pose pose, MultiBufferSource buffers, Matrix4f face, float width, float height) {
    }

    protected void applyAdditionalTransforms(T blockEntity, PoseStack poseStack) {
    }

    private void drawHeader(MultiBufferSource bufferSource, Matrix4f matrix, T blockEntity, LayoutProfile profile) {
        if (profile.headerHeight <= 0 && !profile.showWeatherIcon && !profile.showClock) {
            return;
        }
        if (profile.showWeatherIcon && blockEntity.getLevel() != null) {
            ResourceLocation weather = getWeatherTexture(blockEntity);
            if (weather != null) {
                drawTexturedQuad(bufferSource, matrix, weather, 7, 0.5F, 9, 9, 1, 1, 1, 1, ICON_DEPTH);
            }
        }
        String clock = profile.showClock && blockEntity.getLevel() != null
                ? com.lx862.jcm.mod.scripting.pids.PIDSComponent.formatClock(blockEntity.getLevel().getDayTime(), true, true, true, false) : "";
        if (profile.showClock) {
            drawRightAligned(bufferSource, matrix, clock, displayWidth - 7, 1.5F, 0xFFFFFFFF);
        }
    }

    private void renderRow(
            MultiBufferSource bufferSource, Matrix4f matrix, T blockEntity, LayoutProfile profile,
            float rowY, float rowHeight, String customMessage,
            ArrivalResponse arrival, boolean mixedCarLength) {
        boolean pids1a = isPids1a(profile);
        float margin = pids1a ? PIDS_1A_SIDE_PADDING : 7.0F;
        float textScale = Math.min(pids1a ? PIDS_1A_SCALE : ARRIVAL_SCALE, rowHeight / 10.0F);
        Matrix4f row = new Matrix4f(matrix).translate(margin, rowY, 0).scale(textScale, textScale, 1);
        float width = (displayWidth - 2 * margin) / textScale;
        if (arrival == null && customMessage.isEmpty()) {
            return;
        }

        RowDisplay display = arrival == null
                ? new RowDisplay(cycleDisplayValues(blockEntity, customMessage, getCycleDuration(profile)), true)
                : getRowDisplay(blockEntity, profile, arrival, customMessage);
        String text = arrival == null
                ? parseCustomMessageVariables(blockEntity, display.text(), null)
                : getRenderedRowText(blockEntity, display.text(), display.renderingCustomMessage(), arrival, pids1a);
        if (display.renderingCustomMessage()) {
            drawOverflowText(bufferSource, row, text, 0, 0, width, profile.textOverflowMode, profile.textColor);
            return;
        }

        // Upstream renders the route number inline. A disabled platform column
        // reserves no space, and never generates a zero-width badge.
        boolean platformShown = profile.showPlatformColumn && !blockEntity.platformNumberHidden();
        float etaWidth = pids1a ? 30 : 22;
        float destinationWidth = width - (pids1a ? 32 : 30);
        if (platformShown) {
            String label = cycleDisplayValues(blockEntity, arrival.getPlatformName(), SWITCH_LANG_DURATION);
            drawPlatformBadge(bufferSource, row, label, width - 40, arrival.getRouteColor());
            destinationWidth = width - 44;
        }
        drawOverflowText(bufferSource, row, text, 0, 0, destinationWidth, profile.textOverflowMode, profile.textColor);
        String eta = getEtaDisplay(blockEntity, profile, arrival, display.text(), mixedCarLength);
        drawRightAlignedOverflow(bufferSource, row, eta, width, 0, etaWidth, PidsPresetCatalog.TextOverflowMode.STRETCH, profile.textColor);
    }

    private void drawPlatformBadge(MultiBufferSource buffers, Matrix4f row, String label, float x, int color) {
        drawTexturedQuad(buffers, row, PLATFORM_CIRCLE_TEXTURE, x, 0, 10, 10,
                colorRed(color), colorGreen(color), colorBlue(color), 1, ICON_DEPTH);
        Matrix4f text = new Matrix4f(row).translate(x + 5, 2, 0).scale(0.85F, 0.85F, 1);
        drawCentered(buffers, text, label, 0, 0, 8, PidsPresetCatalog.TextOverflowMode.SCALE, 0xFFFFFFFF);
    }

    private static boolean hasMixedCarLengths(ObjectArrayList<ArrivalResponse> arrivals) {
        int expectedCars = -1;
        for (ArrivalResponse arrival : arrivals) {
            if (expectedCars < 0) {
                expectedCars = arrival.getCarCount();
            } else if (arrival.getCarCount() != expectedCars) {
                return true;
            }
        }
        return false;
    }

    private static RowDisplay getRowDisplay(PIDSBlockEntity blockEntity, LayoutProfile profile, ArrivalResponse arrival, String customMessage) {
        if (isPids1a(profile) && !customMessage.isEmpty()) {
            return new RowDisplay(cycleDisplayValues(blockEntity, customMessage, getCycleDuration(profile)), true);
        }

        String[] destinationOptions = getDestinationOptions(profile, arrival);
        String[] customMessageOptions = PidsCustomMessageSupport.splitForDisplay(customMessage);
        int destinationCount = destinationOptions.length;
        int messageCount = destinationCount + customMessageOptions.length;
        if (messageCount <= 0) {
            return new RowDisplay("?", false);
        }

        long gameTime = blockEntity.getLevel() == null ? 0L : blockEntity.getLevel().getGameTime();
        int cycleIndex = (int) (gameTime / getCycleDuration(profile)) % messageCount;
        boolean renderingCustomMessage = customMessageOptions.length > 0 && cycleIndex >= destinationCount;
        if (renderingCustomMessage) {
            return new RowDisplay(customMessageOptions[cycleIndex - destinationCount], true);
        }

        return new RowDisplay(decorateDestinationLabel(profile, arrival, destinationOptions[cycleIndex]), false);
    }

    private static String[] getDestinationOptions(LayoutProfile profile, ArrivalResponse arrival) {
        if (isPids1a(profile)) {
            return Pids1aRuntimeLogic.getDestinationOptions(
                    arrival.getRouteNumber(),
                    arrival.getRouteName(),
                    arrival.getDestination(),
                    arrival.getCircularState());
        }

        return PidsDestinationOptions.getStandardDestinationOptions(
                arrival.getRouteNumber(),
                arrival.getDestination(),
                true, false);
    }

    private static String decorateDestinationLabel(LayoutProfile profile, ArrivalResponse arrival, String destination) {
        if (isPids1a(profile)) {
            return destination;
        }
        return PidsDestinationFormatter.decorate(arrival.getCircularState(), arrival.getIsTerminating(), destination);
    }

    static String getRenderedRowText(PIDSBlockEntity blockEntity, String rowText, boolean renderingCustomMessage, ArrivalResponse arrival, boolean pids1a) {
        if (!renderingCustomMessage) {
            return rowText;
        }
        rowText = PidsCustomMessageFormatter.decorate(rowText, arrival, pids1a);
        return parseCustomMessageVariables(blockEntity, rowText, arrival);
    }

    private static String getEtaDisplay(PIDSBlockEntity blockEntity, LayoutProfile profile, ArrivalResponse arrival, String destinationDisplay, boolean mixedCarLength) {
        if (!isPids1a(profile)) {
            long etaMillis = ArrivalTimeSupport.remainingMillis(
                    arrival.getArrival(),
                    ArrivalsCacheClient.INSTANCE.getMillisOffset(),
                    System.currentTimeMillis());
            long gameTime = blockEntity.getLevel() == null ? 0L : blockEntity.getLevel().getGameTime();
            return PidsEtaCycleFormatter.getEtaDisplay(destinationDisplay, etaMillis, arrival.getCarCount(), mixedCarLength, gameTime);
        }

        String etaCycle = Pids1aRuntimeLogic.getEtaCycle(
                arrival.getArrival(),
                ArrivalsCacheClient.INSTANCE.getMillisOffset(),
                System.currentTimeMillis());
        String eta = cycleDisplayValues(blockEntity, etaCycle, SWITCH_LANG_DURATION);
        if (!mixedCarLength) {
            return eta;
        }
        String cars = cycleDisplayValues(blockEntity, Pids1aRuntimeLogic.getCarCycle(arrival.getCarCount()), SWITCH_LANG_DURATION);
        return cycleDisplayValues(blockEntity, eta + "|" + cars, 120L);
    }

    private static long getCycleDuration(LayoutProfile profile) {
        return isPids1a(profile) ? 60L : SWITCH_LANG_DURATION;
    }

    private static boolean consumesArrival(LayoutProfile profile, boolean hidden, String customMessage, ArrivalResponse arrival) {
        if (hidden || arrival == null) {
            return false;
        }
        return !isPids1a(profile) || customMessage.isEmpty();
    }

    private static boolean isPids1a(LayoutProfile profile) {
        return profile.nativeMvpScriptRenderer();
    }

    private static String cycleDisplayValues(PIDSBlockEntity blockEntity, String value, long cycleDuration) {
        String[] options = PidsRenderSupport.splitCycleValues(value);
        if (options.length == 0) {
            return "";
        }
        long gameTime = blockEntity.getLevel() == null ? 0L : blockEntity.getLevel().getGameTime();
        int cycleIndex = (int) ((gameTime / Math.max(1L, cycleDuration)) % options.length);
        return options[cycleIndex];
    }

    private void drawPanel(MultiBufferSource bufferSource, Matrix4f matrix, LayoutProfile profile) {
        if (profile.backgroundTexture == null) {
            drawRect(bufferSource, matrix, 0, 0, displayWidth, displayHeight, profile.backgroundColor);
        } else {
            drawTexturedQuad(bufferSource, matrix, profile.backgroundTexture, 0, 0, displayWidth, displayHeight, 1, 1, 1, 1, 0);
        }
    }

    private static void drawTexturedQuad(
            MultiBufferSource bufferSource,
            Matrix4f matrix,
            ResourceLocation texture,
            float x,
            float y,
            float width,
            float height,
            float red,
            float green,
            float blue,
            float alpha,
            float z) {
        var frame = com.lx862.jcm.mod.client.screen.PidsAnimation.current(texture);
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.text(texture));
        addTexturedVertex(consumer, matrix, x, y + height, z, 0.0F, frame.bottom(), red, green, blue, alpha);
        addTexturedVertex(consumer, matrix, x + width, y + height, z, 1.0F, frame.bottom(), red, green, blue, alpha);
        addTexturedVertex(consumer, matrix, x + width, y, z, 1.0F, frame.top(), red, green, blue, alpha);
        addTexturedVertex(consumer, matrix, x, y, z, 0.0F, frame.top(), red, green, blue, alpha);
    }

    private static void addTexturedVertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z, float u, float v, float red, float green, float blue, float alpha) {
        consumer.addVertex(matrix, x, y, z)
                .setColor(red, green, blue, alpha)
                .setUv(u, v)
                .setLight(LightTexture.FULL_BRIGHT);
    }

    private static ResourceLocation getWeatherTexture(PIDSBlockEntity blockEntity) {
        if (blockEntity.getLevel() == null) {
            return null;
        }
        if (blockEntity.getLevel().isThundering()) {
            return WEATHER_THUNDER_TEXTURE;
        }
        if (blockEntity.getLevel().isRaining()) {
            return WEATHER_RAINY_TEXTURE;
        }
        return WEATHER_SUNNY_TEXTURE;
    }

    private static float colorRed(int color) {
        return ((color >> 16) & 0xFF) / 255.0F;
    }

    private static float colorGreen(int color) {
        return ((color >> 8) & 0xFF) / 255.0F;
    }

    private static float colorBlue(int color) {
        return (color & 0xFF) / 255.0F;
    }

    private void drawCentered(
            MultiBufferSource bufferSource,
            Matrix4f matrix,
            String text,
            float centerX,
            float y,
            float maxWidth,
            PidsPresetCatalog.TextOverflowMode overflowMode,
            int color) {
        float renderedWidth = getRenderedTextWidth(text, maxWidth, overflowMode);
        float x = centerX - renderedWidth / 2.0F;
        drawOverflowText(bufferSource, matrix, text, x, y, maxWidth, overflowMode, color);
    }

    private void drawRightAligned(MultiBufferSource bufferSource, Matrix4f matrix, String text, float rightX, float y, int color) {
        float x = rightX - getTextWidth(text);
        drawText(bufferSource, matrix, text, x, y, color);
    }

    private void drawRightAlignedOverflow(
            MultiBufferSource bufferSource,
            Matrix4f matrix,
            String text,
            float rightX,
            float y,
            float maxWidth,
            PidsPresetCatalog.TextOverflowMode overflowMode,
            int color) {
        float renderedWidth = getRenderedTextWidth(text, maxWidth, overflowMode);
        float x = rightX - renderedWidth;
        drawOverflowText(bufferSource, matrix, text, x, y, maxWidth, overflowMode, color);
    }

    private void drawText(MultiBufferSource bufferSource, Matrix4f matrix, String text, float x, float y, int color) {
        Component component = getFontStyledComponent(text);
        font.drawInBatch(component.getVisualOrderText(), x, y, color, false, new Matrix4f(matrix).translate(0, 0, TEXT_DEPTH), bufferSource, Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
    }

    private void drawOverflowText(
            MultiBufferSource bufferSource,
            Matrix4f matrix,
            String text,
            float x,
            float y,
            float maxWidth,
            PidsPresetCatalog.TextOverflowMode overflowMode,
            int color) {
        if (!(maxWidth > 0) || text.isEmpty()) {
            return;
        }
        int rawWidth = Math.max(1, getTextWidth(text));
        if (rawWidth <= maxWidth) {
            drawText(bufferSource, matrix, text, x, y, color);
            return;
        }

        if (overflowMode == PidsPresetCatalog.TextOverflowMode.MARQUEE) {
            drawText(bufferSource, matrix, buildMarqueeText(text, maxWidth), x, y, color);
            return;
        }

        float scaleFactor = maxWidth / rawWidth;
        float vertical = overflowMode == PidsPresetCatalog.TextOverflowMode.SCALE ? scaleFactor : 1;
        Matrix4f transformed = new Matrix4f(matrix)
                .translate(x, y + font.lineHeight * (1 - vertical) / 2, 0)
                .scale(scaleFactor, vertical, 1);
        drawText(bufferSource, transformed, text, 0, 0, color);
    }

    private void drawRect(MultiBufferSource bufferSource, Matrix4f matrix, float x, float y, float width, float height, int color) {
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.debugQuads());
        consumer.addVertex(matrix, x, y, 0.0F).setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >> 24) & 0xFF);
        consumer.addVertex(matrix, x, y + height, 0.0F).setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >> 24) & 0xFF);
        consumer.addVertex(matrix, x + width, y + height, 0.0F).setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >> 24) & 0xFF);
        consumer.addVertex(matrix, x + width, y, 0.0F).setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >> 24) & 0xFF);
    }

    private int getTextWidth(String text) {
        return font.width(getFontStyledComponent(text));
    }

    private float getRenderedTextWidth(String text, float maxWidth, PidsPresetCatalog.TextOverflowMode overflowMode) {
        int rawWidth = getTextWidth(text);
        if (rawWidth <= maxWidth) {
            return rawWidth;
        }
        return overflowMode == PidsPresetCatalog.TextOverflowMode.MARQUEE
                ? Math.min(getTextWidth(buildMarqueeText(text, maxWidth)), maxWidth)
                : maxWidth;
    }

    private String buildMarqueeText(String text, float maxWidth) {
        if (getTextWidth(text) <= maxWidth) {
            return text;
        }

        String loop = text + "   ";
        String doubled = loop + loop;
        long gameTime = net.minecraft.client.Minecraft.getInstance().level == null ? 0L : net.minecraft.client.Minecraft.getInstance().level.getGameTime();
        int start = (int) ((gameTime / 8L) % loop.length());
        String candidate = doubled.substring(start, Math.min(doubled.length(), start + loop.length()));
        while (getTextWidth(candidate) > maxWidth && candidate.length() > 1) {
            candidate = candidate.substring(0, candidate.length() - 1);
        }
        return candidate;
    }

    private Component getFontStyledComponent(String text) {
        if (activeFont == null) {
            return Component.literal(text);
        }
        return Component.literal(text).setStyle(Style.EMPTY.withFont(activeFont));
    }

    private static String parseCustomMessageVariables(PIDSBlockEntity blockEntity, String text, ArrivalResponse arrival) {
        if (blockEntity.getLevel() == null || text.isEmpty()) {
            return text;
        }

        return PidsRuntimeTextResolver.resolve(
                text,
                new Position(
                        blockEntity.getBlockPos().getX(),
                        blockEntity.getBlockPos().getY(),
                        blockEntity.getBlockPos().getZ()),
                blockEntity.getPlatformIds(),
                blockEntity.getLevel().getDayTime(),
                blockEntity.getLevel().isRaining(),
                blockEntity.getLevel().isThundering(),
                blockEntity.getLevel().players().size(),
                VehicleRuntimeBridge.getStates(),
                arrival,
                name -> cycleDisplayValues(blockEntity, name, SWITCH_LANG_DURATION));
    }

    private record LayoutProfile(
            int backgroundColor, int textColor, boolean showClock, boolean showPlatformColumn,
            float headerHeight, ResourceLocation backgroundTexture, boolean showWeatherIcon,
            boolean nativeMvpScriptRenderer, PidsPresetCatalog.TextOverflowMode textOverflowMode,
            ResourceLocation font, String presetId, PidsPresetCatalog.PresetDefinition preset) {
        private static LayoutProfile of(PIDSBlockEntity blockEntity) {
            String id = blockEntity.getPresetId();
            PidsPresetCatalog.PresetDefinition preset = PidsPresetCatalog.getPreset(id);
            if (preset == null || !preset.isAllowedFor(blockEntity.getPIDSType()) || !preset.isSupportedInMvp()) {
                id = blockEntity.getDefaultPresetId();
                preset = PidsPresetCatalog.getPreset(id);
            }
            if (isNativeMvpScriptRenderer(id, preset)) {
                return new LayoutProfile(0xFF151515, 0xFFFC9700, false, false, 0, null, false,
                        true, PidsPresetCatalog.TextOverflowMode.STRETCH, null, id, preset);
            }
            boolean lcd = "lcd_pids".equals(id);
            boolean weather = preset != null && preset.showWeather();
            boolean clock = preset != null && preset.showClock();
            boolean header = preset != null && preset.topPadding();
            int textColor = preset == null ? (lcd ? 0xEADD9A : 0) : preset.textColor();
            return new LayoutProfile(lcd ? 0xFF040404 : 0xFFE7E7E7, withAlpha(textColor), clock,
                    preset == null ? !lcd : !preset.hidePlatform(), header ? 9 : 0,
                    preset == null ? null : preset.background(), weather, false,
                    preset == null ? PidsPresetCatalog.TextOverflowMode.STRETCH : preset.textOverflowMode(),
                    preset == null ? DEFAULT_FONT : preset.font(), id, preset);
        }

        private boolean usesRvArtwork() {
            return backgroundTexture != null && (presetId.equals("rv_pids") || presetId.startsWith("door_cls_")
                    || backgroundTexture.getPath().startsWith("textures/block/pids/rv_"));
        }

        private boolean isPresetRowHidden(int rowIndex) {
            return preset == null ? presetId.startsWith("door_cls_") && rowIndex < 3 : preset.isRowHidden(rowIndex);
        }
    }

    private static boolean isNativeMvpScriptRenderer(String presetId, PidsPresetCatalog.PresetDefinition preset) {
        return preset == null ? "pids_1a".equals(presetId) : preset.usesNativeMvpRenderer();
    }

    private static int withAlpha(int rgb) {
        return 0xFF000000 | rgb;
    }

    private record RowDisplay(String text, boolean renderingCustomMessage) {
    }
}
