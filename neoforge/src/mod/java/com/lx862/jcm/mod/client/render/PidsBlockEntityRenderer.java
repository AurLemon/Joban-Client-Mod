package com.lx862.jcm.mod.client.render;

import com.lx862.jcm.mod.block.JCMPIDSBlock;
import com.lx862.jcm.mod.block.entity.PIDSBlockEntity;
import com.lx862.jcm.mod.client.debug.JcmDebugLog;
import com.lx862.jcm.mod.client.screen.PidsPresetCatalog;
import com.lx862.jcm.mod.scripting.vehicle.PidsRuntimeTextResolver;
import com.lx862.jcm.mod.scripting.vehicle.VehicleRuntimeBridge;
import com.lx862.jcm.mod.util.PidsDynamicTextResolver;
import com.lx862.jcm.mod.util.PidsPlatformResolver;
import com.lx862.jcm.mod.util.PidsVehicleSelector;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.StringJoiner;
import net.minecraft.client.gui.Font;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.renderer.blockentity.BlockEntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.block.state.BlockState;
import org.mtr.core.data.Platform;
import org.mtr.core.data.Position;
import org.mtr.core.data.Route;
import org.mtr.core.operation.ArrivalResponse;
import org.mtr.data.ArrivalsCacheClient;
import org.mtr.libraries.it.unimi.dsi.fastutil.longs.LongArrayList;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.joml.Matrix4f;

public class PidsBlockEntityRenderer<T extends PIDSBlockEntity> implements BlockEntityRenderer<T> {
    private static final DateTimeFormatter CLOCK_FORMATTER = DateTimeFormatter.ofPattern("HH:mm");
    private static final int SWITCH_LANG_DURATION = 60;
    private static final float PIDS_1A_TOP_PADDING = 5.0F;
    private static final float PIDS_1A_SIDE_PADDING = 3.0F;
    private static final float PIDS_1A_ETA_WIDTH = 30.0F;
    private static final ResourceLocation WEATHER_SUNNY_TEXTURE = ResourceLocation.parse("jsblock:textures/block/pids/weather_sunny.png");
    private static final ResourceLocation WEATHER_RAINY_TEXTURE = ResourceLocation.parse("jsblock:textures/block/pids/weather_rainy.png");
    private static final ResourceLocation WEATHER_THUNDER_TEXTURE = ResourceLocation.parse("jsblock:textures/block/pids/weather_thunder.png");
    private static final ResourceLocation PLATFORM_CIRCLE_TEXTURE = ResourceLocation.parse("jsblock:textures/block/pids/plat_circle.png");
    private static final ResourceLocation DEFAULT_FONT = ResourceLocation.parse("mtr:mtr");

    private final Font font;
    private final float displayWidth;
    private final float displayHeight;
    private final float scale;
    private final float xOffset;
    private final float yOffset;
    private final float zOffset;
    private final float xTiltDegrees;
    private ResourceLocation activeFont = DEFAULT_FONT;

    public PidsBlockEntityRenderer(
            BlockEntityRendererProvider.Context context,
            float displayWidth,
            float displayHeight,
            float scale,
            float xOffset,
            float yOffset,
            float zOffset,
            float xTiltDegrees) {
        this.font = context.getFont();
        this.displayWidth = displayWidth;
        this.displayHeight = displayHeight;
        this.scale = scale;
        this.xOffset = xOffset;
        this.yOffset = yOffset;
        this.zOffset = zOffset;
        this.xTiltDegrees = xTiltDegrees;
    }

    @Override
    public void render(T blockEntity, float partialTick, PoseStack poseStack, MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        if (!blockEntity.isKeyBlock()) {
            return;
        }

        BlockState state = blockEntity.getBlockState();
        if (!(state.getBlock() instanceof JCMPIDSBlock)) {
            return;
        }

        Direction facing = state.getValue(JCMPIDSBlock.FACING);
        LayoutProfile profile = LayoutProfile.of(blockEntity);
        activeFont = profile.font();
        String[] customMessages = blockEntity.getCustomMessages();
        boolean[] rowHidden = blockEntity.getRowHidden();
        LongArrayList targetPlatforms = PidsPlatformResolver.resolvePlatformIds(blockEntity.getBlockPos(), blockEntity.getPlatformIds());
        ObjectArrayList<ArrivalResponse> arrivals = ArrivalsCacheClient.INSTANCE.requestArrivals(targetPlatforms);
        boolean mixedCarLength = hasMixedCarLengths(arrivals);
        logSuspiciousState(blockEntity, profile, customMessages, rowHidden, targetPlatforms, arrivals, mixedCarLength);

        renderDisplayFace(blockEntity, poseStack, bufferSource, facing, profile, customMessages, rowHidden, targetPlatforms, arrivals, mixedCarLength, false);
        renderDisplayFace(blockEntity, poseStack, bufferSource, facing, profile, customMessages, rowHidden, targetPlatforms, arrivals, mixedCarLength, true);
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
            boolean backFace) {
        poseStack.pushPose();
        poseStack.translate(0.5D, 0.5D, 0.5D);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F - facing.toYRot()));
        PidsRenderCalibration.Transform calibration = PidsRenderCalibration.getEffectiveTransform(blockEntity.getPIDSType()).transform(backFace);
        poseStack.translate(
                getXOffset(blockEntity, backFace) + calibration.x(),
                getYOffset(blockEntity, backFace) + calibration.y(),
                getZOffset(blockEntity, backFace) + calibration.z());
        float xTiltDegrees = getXTiltDegrees(blockEntity, backFace) + calibration.tilt();
        if (xTiltDegrees != 0.0F) {
            poseStack.mulPose(Axis.XP.rotationDegrees(xTiltDegrees));
        }
        poseStack.mulPose(Axis.ZP.rotationDegrees(180.0F));
        poseStack.scale(scale, scale, scale);
        applyAdditionalTransforms(blockEntity, poseStack);
        if (backFace) {
            // Reverse the local x axis so text is readable from the rear.
            poseStack.translate(displayWidth, 0.0F, 0.0F);
            poseStack.mulPose(Axis.YP.rotationDegrees(180.0F));
        }

        Matrix4f matrix = poseStack.last().pose();
        drawPanel(bufferSource, matrix, profile);
        drawBackgroundTexture(bufferSource, matrix, profile);

        if (profile.showHeader) {
            drawHeader(bufferSource, matrix, blockEntity, targetPlatforms, profile);
        }

        int visibleRowCount = isPids1a(profile) ? Math.min(Pids1aRuntimeLogic.MAX_ROWS, customMessages.length) : customMessages.length;
        float rowsTop = profile.showHeader ? profile.headerHeight + profile.contentPaddingTop : profile.contentPaddingTop;
        float contentBottom = isPids1a(profile) ? displayHeight : displayHeight - 4.0F;
        float rowHeight = Math.max(12.0F, (contentBottom - rowsTop) / Math.max(1, visibleRowCount));

        int arrivalIndex = 0;
        for (int rowIndex = 0; rowIndex < visibleRowCount; rowIndex++) {
            float rowY = rowsTop + rowIndex * rowHeight;
            boolean hidden = profile.isPresetRowHidden(rowIndex) || (rowIndex < rowHidden.length && rowHidden[rowIndex]);
            String customMessage = rowIndex < customMessages.length ? PidsCustomMessageSupport.normalize(customMessages[rowIndex]) : "";
            ArrivalResponse arrival = hidden || arrivalIndex >= arrivals.size() ? null : arrivals.get(arrivalIndex);

            renderRow(bufferSource, matrix, blockEntity, profile, targetPlatforms, rowY, rowHeight, rowIndex, customMessage, hidden, arrival, mixedCarLength);

            if (consumesArrival(profile, hidden, customMessage, arrival)) {
                arrivalIndex++;
            }
        }

        poseStack.popPose();
    }

    protected void applyAdditionalTransforms(T blockEntity, PoseStack poseStack) {
    }

    protected float getXOffset(T blockEntity, boolean backFace) {
        return xOffset;
    }

    protected float getYOffset(T blockEntity, boolean backFace) {
        return yOffset;
    }

    protected float getZOffset(T blockEntity, boolean backFace) {
        return backFace ? -zOffset : zOffset;
    }

    protected float getXTiltDegrees(T blockEntity, boolean backFace) {
        return xTiltDegrees;
    }

    private void drawHeader(MultiBufferSource bufferSource, Matrix4f matrix, T blockEntity, LongArrayList targetPlatforms, LayoutProfile profile) {
        drawRect(bufferSource, matrix, 1.0F, 1.0F, displayWidth - 2.0F, profile.headerHeight, profile.headerBackgroundColor);
        float headerContentY = profile.headerContentYOffset;

        if (profile.showWeatherIcon && blockEntity.getLevel() != null) {
            ResourceLocation weatherTexture = getWeatherTexture(blockEntity);
            if (weatherTexture != null) {
                drawTexturedQuad(bufferSource, matrix, weatherTexture, 3.0F, 3.0F + headerContentY, 8.0F, 8.0F, 1.0F, 1.0F, 1.0F, profile.headerIconAlpha, -0.012F);
            }
        }

        String left = getHeaderLeft(blockEntity, targetPlatforms, profile);
        float headerTextX = profile.showWeatherIcon ? 13.0F : 4.0F;
        drawText(bufferSource, matrix, clampToWidth(left, (int) (displayWidth - 48)), headerTextX, 4.0F + headerContentY, profile.headerTextColor);

        if (profile.showClock) {
            String clock = LocalTime.now().format(CLOCK_FORMATTER);
            drawRightAligned(bufferSource, matrix, clock, displayWidth - 4.0F, 4.0F + headerContentY, profile.headerTextColor);
        }

        if (profile.showPlatformSummary) {
            drawText(bufferSource, matrix, clampToWidth(getPlatformSummary(blockEntity, targetPlatforms), (int) displayWidth - 8), 4.0F, profile.headerHeight - 7.0F + headerContentY, profile.subHeaderTextColor);
        }
    }

    private void renderRow(
            MultiBufferSource bufferSource,
            Matrix4f matrix,
            T blockEntity,
            LayoutProfile profile,
            LongArrayList targetPlatforms,
            float rowY,
            float rowHeight,
            int rowIndex,
            String customMessage,
            boolean hidden,
            ArrivalResponse arrival,
            boolean mixedCarLength) {
        boolean pids1a = isPids1a(profile);
        float left = pids1a ? PIDS_1A_SIDE_PADDING : 4.0F;
        float right = pids1a ? displayWidth - PIDS_1A_SIDE_PADDING : displayWidth - 4.0F;
        float innerTop = pids1a ? rowY : rowY + 1.0F;
        float innerHeight = rowHeight - 2.0F;
        float rowContentTop = innerTop + profile.rowContentYOffset;

        if (profile.stripedRows && rowIndex % 2 == 0) {
            drawRect(bufferSource, matrix, 2.0F, rowY, displayWidth - 4.0F, rowHeight - 1.0F, profile.rowStripeColor);
        }

        if (hidden) {
            if (!customMessage.isEmpty()) {
                drawOverflowText(
                        bufferSource,
                        matrix,
                        parseCustomMessageVariables(blockEntity, customMessage, null),
                        left,
                        rowContentTop + 1.0F,
                        right - left,
                        profile.textOverflowMode,
                        profile.emphasisTextColor);
            }
            return;
        }

        if (arrival == null) {
            if (!customMessage.isEmpty()) {
                drawOverflowText(
                        bufferSource,
                        matrix,
                        parseCustomMessageVariables(blockEntity, customMessage, null),
                        left,
                        rowContentTop + 1.0F,
                        right - left,
                        profile.textOverflowMode,
                        profile.emphasisTextColor);
            }
            return;
        }

        RowDisplay rowDisplay = getRowDisplay(blockEntity, profile, arrival, customMessage);
        float etaWidth = pids1a ? PIDS_1A_ETA_WIDTH : profile.etaWidth;
        float platformWidth = profile.showPlatformColumn ? profile.platformWidth : 0.0F;
        float routeWidth = profile.showRouteBadge ? profile.routeBadgeWidth : 0.0F;
        float destinationLeft = left;

        if (profile.showRouteBadge) {
            int routeColor = normalizeColor(arrival.getRouteColor(), profile.routeBadgeFallbackColor);
            drawRect(bufferSource, matrix, left, innerTop, routeWidth, innerHeight, routeColor);
            drawCentered(
                    bufferSource,
                    matrix,
                    PidsRouteBadgeFormatter.format(arrival.getRouteNumber()),
                    left + routeWidth / 2.0F,
                    rowContentTop + 1.0F,
                    routeWidth - 4.0F,
                    PidsPresetCatalog.TextOverflowMode.SCALE,
                    contrastTextColor(routeColor));
            destinationLeft += routeWidth + 3.0F;
        }

        boolean renderArrivalDetails = !rowDisplay.renderingCustomMessage();
        float etaLeft = right - etaWidth;
        float platformLeft = etaLeft - (profile.showPlatformColumn ? platformWidth + 3.0F : 0.0F);
        float destinationWidth = (profile.showPlatformColumn ? platformLeft : etaLeft) - destinationLeft - (pids1a ? 0.0F : 2.0F);

        if (profile.showPlatformColumn && renderArrivalDetails) {
            int platformBadgeColor = normalizeColor(arrival.getRouteColor(), profile.platformBadgeColor);
            float platformBadgeTop = rowContentTop + profile.platformBadgeYOffset;
            if (profile.showPlatformCircle) {
                drawTexturedQuad(bufferSource, matrix, PLATFORM_CIRCLE_TEXTURE, platformLeft, platformBadgeTop, platformWidth, innerHeight, colorRed(platformBadgeColor), colorGreen(platformBadgeColor), colorBlue(platformBadgeColor), 1.0F, -0.012F);
            } else {
                drawRect(bufferSource, matrix, platformLeft, platformBadgeTop, platformWidth, innerHeight, platformBadgeColor);
            }
            drawCentered(
                    bufferSource,
                    matrix,
                    getPlatformShortLabel(blockEntity, targetPlatforms, arrival),
                    platformLeft + platformWidth / 2.0F,
                    platformBadgeTop + 1.0F,
                    platformWidth - 4.0F,
                    PidsPresetCatalog.TextOverflowMode.SCALE,
                    profile.showPlatformCircle ? contrastTextColor(platformBadgeColor) : profile.platformBadgeTextColor);
        }

        String rowText = getRenderedRowText(blockEntity, rowDisplay.text(), rowDisplay.renderingCustomMessage(), arrival, pids1a);

        drawOverflowText(
                bufferSource,
                matrix,
                rowText,
                destinationLeft,
                rowContentTop + 1.0F,
                destinationWidth,
                profile.textOverflowMode,
                rowDisplay.renderingCustomMessage() ? profile.emphasisTextColor : profile.textColor);

        if (!renderArrivalDetails) {
            return;
        }

        String etaLabel = getEtaDisplay(blockEntity, profile, arrival, rowDisplay.text(), mixedCarLength);
        drawRightAlignedOverflow(
                bufferSource,
                matrix,
                etaLabel,
                right,
                rowContentTop + 1.0F,
                etaWidth,
                pids1a ? PidsPresetCatalog.TextOverflowMode.STRETCH : profile.textOverflowMode,
                profile.textColor);
    }

    private String getHeaderLeft(T blockEntity, LongArrayList targetPlatforms, LayoutProfile profile) {
        if (!targetPlatforms.isEmpty()) {
            long platformId = targetPlatforms.getLong(0);
            Platform platform = PidsPlatformResolver.resolvePlatform(platformId);
            if (platform != null) {
                String station = blankToNull(platform.getStationName());
                String platformName = blankToNull(platform.getName());
                if (station != null && platformName != null && profile.showStationAndPlatform) {
                    return station + " - " + platformName;
                }
                String fallback = station != null ? station : platformName;
                if (fallback != null) {
                    return fallback;
                }
            }
        }

        return blockEntity.getPresetId().replace('_', ' ').toUpperCase(Locale.ROOT);
    }

    private String getPlatformSummary(T blockEntity, LongArrayList targetPlatforms) {
        if (blockEntity.getPlatformIds().isEmpty()) {
            return targetPlatforms.isEmpty() ? "AUTO: NONE" : "AUTO: " + summarizePlatformIds(targetPlatforms);
        }
        return "PLATFORMS: " + summarizePlatformIds(targetPlatforms);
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

    private static String getDestinationLabel(LayoutProfile profile, ArrivalResponse arrival) {
        String destination = PidsRenderSupport.fallbackNullOnly(arrival.getDestination(), "?").trim();
        return PidsDestinationFormatter.decorate(arrival.getCircularState(), arrival.getIsTerminating(), destination);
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
                profile.embedRouteIntoDestination,
                profile.showRouteBadge);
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

    private static String[] splitDisplayValues(String value) {
        return PidsRenderSupport.splitDisplayValuesPreserveEmpty(value);
    }

    private static String getPlatformShortLabel(PIDSBlockEntity blockEntity, LongArrayList targetPlatforms, ArrivalResponse arrival) {
        if (blockEntity.platformNumberHidden()) {
            return "--";
        }

        String name = arrival.getPlatformName();
        if (name != null && name.isEmpty()) {
            name = null;
        }
        if (name == null) {
            name = getPlatformName(blockEntity, targetPlatforms, arrival.getPlatformId());
        }
        return PidsPlatformBadgeFormatter.format(name);
    }

    private static String getPlatformName(PIDSBlockEntity blockEntity, LongArrayList targetPlatforms, long platformId) {
        Platform platform = PidsPlatformResolver.resolvePlatform(platformId);
        if (platform != null) {
            return fallback(PidsPlatformResolver.getPlatformDisplayName(platform), "?");
        }

        if (platformId == 0L && (blockEntity.getPlatformIds().isEmpty() || !targetPlatforms.isEmpty())) {
            return "AUTO";
        }
        return "?";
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
        if (!mixedCarLength) {
            return cycleDisplayValues(blockEntity, etaCycle, 60L);
        }

        String combinedCycle = etaCycle + "|" + Pids1aRuntimeLogic.getCarCycle(arrival.getCarCount());
        return cycleDisplayValues(blockEntity, combinedCycle, 120L);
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
        drawRect(bufferSource, matrix, 0.0F, 0.0F, displayWidth, displayHeight, profile.backgroundColor);
        drawRect(bufferSource, matrix, 0.0F, 0.0F, displayWidth, 1.0F, profile.borderColor);
        drawRect(bufferSource, matrix, 0.0F, displayHeight - 1.0F, displayWidth, 1.0F, profile.borderColor);
        drawRect(bufferSource, matrix, 0.0F, 0.0F, 1.0F, displayHeight, profile.borderColor);
        drawRect(bufferSource, matrix, displayWidth - 1.0F, 0.0F, 1.0F, displayHeight, profile.borderColor);
    }

    private void drawBackgroundTexture(MultiBufferSource bufferSource, Matrix4f matrix, LayoutProfile profile) {
        if (profile.backgroundTexture == null) {
            return;
        }
        drawTexturedQuad(bufferSource, matrix, profile.backgroundTexture, 0.0F, 0.0F, displayWidth, displayHeight, 1.0F, 1.0F, 1.0F, profile.backgroundTextureAlpha, -0.01F);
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
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entityTranslucent(texture));
        addTexturedVertex(consumer, matrix, x, y + height, z, 0.0F, 1.0F, red, green, blue, alpha);
        addTexturedVertex(consumer, matrix, x + width, y + height, z, 1.0F, 1.0F, red, green, blue, alpha);
        addTexturedVertex(consumer, matrix, x + width, y, z, 1.0F, 0.0F, red, green, blue, alpha);
        addTexturedVertex(consumer, matrix, x, y, z, 0.0F, 0.0F, red, green, blue, alpha);
    }

    private static void addTexturedVertex(VertexConsumer consumer, Matrix4f matrix, float x, float y, float z, float u, float v, float red, float green, float blue, float alpha) {
        consumer.addVertex(matrix, x, y, z)
                .setColor(red, green, blue, alpha)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(LightTexture.FULL_BRIGHT)
                .setNormal(0.0F, 0.0F, 1.0F);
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
        font.drawInBatch(component.getVisualOrderText(), x, y, color, false, matrix, bufferSource, Font.DisplayMode.POLYGON_OFFSET, 0, LightTexture.FULL_BRIGHT);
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
        int rawWidth = Math.max(1, getTextWidth(text));
        if (rawWidth <= maxWidth) {
            drawText(bufferSource, matrix, text, x, y, color);
            return;
        }

        if (overflowMode == PidsPresetCatalog.TextOverflowMode.MARQUEE) {
            drawText(bufferSource, matrix, buildMarqueeText(text, maxWidth), x, y, color);
            return;
        }

        if (overflowMode == PidsPresetCatalog.TextOverflowMode.SCALE || overflowMode == PidsPresetCatalog.TextOverflowMode.STRETCH) {
            float scaleFactor = maxWidth / rawWidth;
            Matrix4f transformed = new Matrix4f(matrix).translate(x, y, 0.0F).scale(scaleFactor, overflowMode == PidsPresetCatalog.TextOverflowMode.STRETCH ? 1.0F : scaleFactor, 1.0F);
            drawText(bufferSource, transformed, text, 0.0F, 0.0F, color);
            return;
        }

        drawText(bufferSource, matrix, clampToWidth(text, (int) maxWidth), x, y, color);
    }

    private void drawRect(MultiBufferSource bufferSource, Matrix4f matrix, float x, float y, float width, float height, int color) {
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.debugQuads());
        consumer.addVertex(matrix, x, y, 0.0F).setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >> 24) & 0xFF);
        consumer.addVertex(matrix, x, y + height, 0.0F).setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >> 24) & 0xFF);
        consumer.addVertex(matrix, x + width, y + height, 0.0F).setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >> 24) & 0xFF);
        consumer.addVertex(matrix, x + width, y, 0.0F).setColor((color >> 16) & 0xFF, (color >> 8) & 0xFF, color & 0xFF, (color >> 24) & 0xFF);
    }

    private String clampToWidth(String text, int maxWidth) {
        if (getTextWidth(text) <= maxWidth) {
            return text;
        }

        String displayText = text;
        while (getTextWidth(displayText + "...") > maxWidth && displayText.length() > 1) {
            displayText = displayText.substring(0, displayText.length() - 1);
        }
        return displayText + "...";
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

    private static String summarizePlatformIds(LongArrayList platformIds) {
        StringBuilder builder = new StringBuilder();
        for (int i = 0; i < platformIds.size(); i++) {
            if (i > 0) {
                builder.append(',');
            }
            builder.append(platformIds.getLong(i));
            if (i >= 3 && platformIds.size() > i + 1) {
                builder.append("...");
                break;
            }
        }
        return builder.toString();
    }

    private static int normalizeColor(int routeColor, int fallbackColor) {
        if ((routeColor & 0xFFFFFF) == 0) {
            return fallbackColor;
        }
        return 0xFF000000 | routeColor;
    }

    private static int contrastTextColor(int backgroundColor) {
        int red = (backgroundColor >> 16) & 0xFF;
        int green = (backgroundColor >> 8) & 0xFF;
        int blue = backgroundColor & 0xFF;
        int luminance = (red * 299 + green * 587 + blue * 114) / 1000;
        return luminance >= 140 ? 0xFF101010 : 0xFFF7F7F7;
    }

    private static String fallback(String value, String fallback) {
        return PidsRenderSupport.fallback(value, fallback);
    }

    private static String joinNonBlank(String first, String second) {
        return PidsRenderSupport.joinNonBlank(first, second);
    }

    private static String blankToNull(String value) {
        return value == null || value.isEmpty() ? null : value;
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
                arrival);
    }

    private static VehicleRuntimeBridge.VehicleRuntimeState findNearestVehicleState(PIDSBlockEntity blockEntity) {
        LongArrayList targetPlatforms = PidsPlatformResolver.resolvePlatformIds(blockEntity.getBlockPos(), blockEntity.getPlatformIds());
        return PidsVehicleSelector.selectNearestVehicle(targetPlatforms, VehicleRuntimeBridge.getStates());
    }

    private void logSuspiciousState(
            T blockEntity,
            LayoutProfile profile,
            String[] customMessages,
            boolean[] rowHidden,
            LongArrayList targetPlatforms,
            ObjectArrayList<ArrivalResponse> arrivals,
            boolean mixedCarLength) {
        VehicleRuntimeBridge.VehicleRuntimeState nearestVehicle =
                PidsVehicleSelector.selectNearestVehicle(targetPlatforms, VehicleRuntimeBridge.getStates());
        VehicleRuntimeBridge.VehicleRuntimeStop displayStop = nearestVehicle == null ? null : PidsDynamicTextResolver.selectDisplayStopForDebug(nearestVehicle);
        List<String> reasons = new ArrayList<>();

        if (targetPlatforms.isEmpty()) {
            reasons.add("no_target_platforms");
        }
        if (!targetPlatforms.isEmpty() && arrivals.isEmpty()) {
            reasons.add("no_arrivals");
        }
        if (!arrivals.isEmpty() && nearestVehicle == null) {
            reasons.add("no_nearest_vehicle");
        }
        if (displayStop != null
                && blankToNull(displayStop.stationName()) == null
                && blankToNull(displayStop.destination()) == null
                && blankToNull(displayStop.customDestination()) == null
                && blankToNull(displayStop.destinationStationName()) == null) {
            reasons.add("empty_display_stop");
        }

        List<String> rowSummaries = new ArrayList<>();
        int visibleRowCount = isPids1a(profile) ? Math.min(Pids1aRuntimeLogic.MAX_ROWS, customMessages.length) : customMessages.length;
        int arrivalIndex = 0;
        for (int rowIndex = 0; rowIndex < visibleRowCount; rowIndex++) {
            boolean hidden = profile.isPresetRowHidden(rowIndex) || (rowIndex < rowHidden.length && rowHidden[rowIndex]);
            String customMessage = rowIndex < customMessages.length ? PidsCustomMessageSupport.normalize(customMessages[rowIndex]) : "";
            ArrivalResponse arrival = hidden || arrivalIndex >= arrivals.size() ? null : arrivals.get(arrivalIndex);

            if (arrival != null) {
                RowDisplay rowDisplay = getRowDisplay(blockEntity, profile, arrival, customMessage);
                String rowText = getRenderedRowText(blockEntity, rowDisplay.text(), rowDisplay.renderingCustomMessage(), arrival, isPids1a(profile));
                String etaLabel = !rowDisplay.renderingCustomMessage() ? getEtaDisplay(blockEntity, profile, arrival, rowDisplay.text(), mixedCarLength) : "";
                String routeNumber = nullToDash(arrival.getRouteNumber());
                String arrivalDestination = nullToDash(arrival.getDestination());
                String arrivalPlatform = nullToDash(arrival.getPlatformName());
                rowSummaries.add(
                        "row=" + rowIndex
                                + ",hidden=" + hidden
                                + ",route=" + routeNumber
                                + ",arrivalDestination=" + arrivalDestination
                                + ",platform=" + arrivalPlatform
                                + ",custom=" + sanitizeForLog(customMessage)
                                + ",display=" + sanitizeForLog(rowDisplay.text())
                                + ",rowText=" + sanitizeForLog(rowText)
                                + ",eta=" + sanitizeForLog(etaLabel));
                if (blankToNull(rowText) == null) {
                    reasons.add("blank_row_text_" + rowIndex);
                }
            }

            if (consumesArrival(profile, hidden, customMessage, arrival)) {
                arrivalIndex++;
            }
        }

        if (reasons.isEmpty()) {
            return;
        }

        String rateLimitKey = blockEntity.getBlockPos().toShortString() + "|" + profile.presetId() + "|" + String.join(",", reasons);
        if (!JcmDebugLog.shouldLog(rateLimitKey, 2000L)) {
            return;
        }

        JcmDebugLog.log("pids", buildSuspiciousStateLog(blockEntity, profile, targetPlatforms, arrivals, nearestVehicle, displayStop, reasons, rowSummaries));
    }

    private String buildSuspiciousStateLog(
            T blockEntity,
            LayoutProfile profile,
            LongArrayList targetPlatforms,
            ObjectArrayList<ArrivalResponse> arrivals,
            VehicleRuntimeBridge.VehicleRuntimeState nearestVehicle,
            VehicleRuntimeBridge.VehicleRuntimeStop displayStop,
            List<String> reasons,
            List<String> rowSummaries) {
        StringJoiner joiner = new StringJoiner(" | ");
        joiner.add("reasons=" + String.join(",", reasons));
        joiner.add("pos=" + blockEntity.getBlockPos().toShortString());
        joiner.add("type=" + blockEntity.getPIDSType());
        joiner.add("preset=" + profile.presetId());
        joiner.add("configuredPlatforms=" + describeConfiguredPlatforms(blockEntity));
        joiner.add("targetPlatforms=" + summarizeLongs(targetPlatforms));
        joiner.add("arrivals=" + summarizeArrivals(arrivals));
        joiner.add("nearestVehicle=" + summarizeVehicle(nearestVehicle));
        joiner.add("displayStop=" + summarizeStop(displayStop));
        joiner.add("rows=" + String.join(" ; ", rowSummaries));
        return joiner.toString();
    }

    private static String describeConfiguredPlatforms(PIDSBlockEntity blockEntity) {
        LongArrayList configured = new LongArrayList();
        blockEntity.getPlatformIds().forEach((long platformId) -> configured.add(platformId));
        return summarizeLongs(configured);
    }

    private static String summarizeLongs(LongArrayList values) {
        if (values == null || values.isEmpty()) {
            return "[]";
        }
        StringJoiner joiner = new StringJoiner(",", "[", "]");
        for (int i = 0; i < values.size(); i++) {
            joiner.add(Long.toString(values.getLong(i)));
        }
        return joiner.toString();
    }

    private static String summarizeArrivals(ObjectArrayList<ArrivalResponse> arrivals) {
        if (arrivals.isEmpty()) {
            return "[]";
        }
        StringJoiner joiner = new StringJoiner(" ; ", "[", "]");
        for (int i = 0; i < arrivals.size(); i++) {
            ArrivalResponse arrival = arrivals.get(i);
            joiner.add(
                    "route=" + nullToDash(arrival.getRouteNumber())
                            + ",destination=" + sanitizeForLog(arrival.getDestination())
                            + ",platformId=" + arrival.getPlatformId()
                            + ",platform=" + sanitizeForLog(arrival.getPlatformName())
                            + ",cars=" + arrival.getCarCount()
                            + ",terminating=" + arrival.getIsTerminating());
        }
        return joiner.toString();
    }

    private static String summarizeVehicle(VehicleRuntimeBridge.VehicleRuntimeState state) {
        if (state == null) {
            return "null";
        }
        return "vehicleId=" + state.vehicleId()
                + ",routeId=" + state.thisRouteId()
                + ",currentPlatformId=" + state.currentPlatformId()
                + ",fullStopsReady=" + state.fullStopsReady()
                + ",stopCount=" + state.stopCount()
                + ",railProgress=" + state.railProgress();
    }

    private static String summarizeStop(VehicleRuntimeBridge.VehicleRuntimeStop stop) {
        if (stop == null) {
            return "null";
        }
        return "platformId=" + stop.platformId()
                + ",station=" + sanitizeForLog(stop.stationName())
                + ",destination=" + sanitizeForLog(stop.destination())
                + ",customDestination=" + sanitizeForLog(stop.customDestination())
                + ",destinationStation=" + sanitizeForLog(stop.destinationStationName())
                + ",distance=" + stop.distance()
                + ",routeSwitchover=" + stop.routeSwitchover();
    }

    private static String sanitizeForLog(String value) {
        if (value == null) {
            return "<null>";
        }
        if (value.isEmpty()) {
            return "<empty>";
        }
        return value.replace('\n', ' ').replace('\r', ' ');
    }

    private static String nullToDash(String value) {
        return value == null ? "<null>" : sanitizeForLog(value);
    }

    private record LayoutProfile(
            int backgroundColor,
            int borderColor,
            int headerBackgroundColor,
            int headerTextColor,
            int subHeaderTextColor,
            int textColor,
            int emphasisTextColor,
            int mutedTextColor,
            int routeBadgeFallbackColor,
            int platformBadgeColor,
            int platformBadgeTextColor,
            int rowStripeColor,
            boolean showHeader,
            boolean showClock,
            boolean showPlatformSummary,
            boolean showStationAndPlatform,
            boolean showRouteBadge,
            boolean showPlatformColumn,
            boolean embedRouteIntoDestination,
            boolean stripedRows,
            float headerHeight,
            float contentPaddingTop,
            float etaWidth,
            float routeBadgeWidth,
            float platformWidth,
            ResourceLocation backgroundTexture,
            float backgroundTextureAlpha,
            boolean showWeatherIcon,
            boolean showPlatformCircle,
            float headerIconAlpha,
            float headerContentYOffset,
            float rowContentYOffset,
            float platformBadgeYOffset,
            boolean nativeMvpScriptRenderer,
            PidsPresetCatalog.TextOverflowMode textOverflowMode,
            ResourceLocation font,
            String presetId) {
        private static LayoutProfile of(PIDSBlockEntity blockEntity) {
            String presetId = blockEntity.getPresetId();
            PidsPresetCatalog.PresetDefinition preset = PidsPresetCatalog.getPreset(presetId);
            boolean nativeMvpScriptRenderer = isNativeMvpScriptRenderer(presetId, preset);
            if (nativeMvpScriptRenderer) {
                return new LayoutProfile(
                        0xEE151515,
                        0xFF2A2A2A,
                        0x00000000,
                        0xFFFC9700,
                        0xFFB36A00,
                        0xFFFC9700,
                        0xFFFC9700,
                        0x88606060,
                        0xFFFC9700,
                        0x00000000,
                        0xFFFC9700,
                        0x18181818,
                        false,
                        preset != null && preset.showClock(),
                        false,
                        false,
                        false,
                        false,
                        true,
                        false,
                        0.0F,
                        5.0F,
                        30.0F,
                        0.0F,
                        0.0F,
                        null,
                        0.92F,
                        preset != null && preset.showWeather(),
                        false,
                        1.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        true,
                        preset == null ? PidsPresetCatalog.TextOverflowMode.STRETCH : preset.textOverflowMode(),
                        null,
                        presetId);
            }

            if ("lcd_pids".equals(presetId)) {
                return new LayoutProfile(
                        0xFF040404,
                        0xFF1F1B0D,
                        0x00000000,
                        withAlpha(preset != null ? preset.textColor() : 0xEADD9A),
                        0xFFB29E56,
                        withAlpha(preset != null ? preset.textColor() : 0xEADD9A),
                        withAlpha(preset != null ? preset.textColor() : 0xEADD9A),
                        0x88786D44,
                        0xFF7B6A2C,
                        0x00000000,
                        withAlpha(preset != null ? preset.textColor() : 0xEADD9A),
                        0x08101010,
                        false,
                        preset != null && preset.showClock(),
                        false,
                        false,
                        false,
                        !(preset != null && preset.hidePlatform()),
                        true,
                        true,
                        0.0F,
                        4.0F,
                        36.0F,
                        0.0F,
                        0.0F,
                        preset == null ? null : preset.background(),
                        0.30F,
                        preset != null && preset.showWeather(),
                        false,
                        1.0F,
                        0.0F,
                        0.0F,
                        0.0F,
                        false,
                        preset == null ? PidsPresetCatalog.TextOverflowMode.STRETCH : preset.textOverflowMode(),
                        null,
                        presetId);
            }

            if (presetId.startsWith("door_cls_")) {
                return new LayoutProfile(
                        0xEAE7E7E7,
                        0xFFAAAAAA,
                        0xF6FFFFFF,
                        0xFF222222,
                        0xFF666666,
                        0xFF111111,
                        0xFF111111,
                        0x88666666,
                        0xFF2C6FBB,
                        0xFFD6D6D6,
                        0xFF111111,
                        0x22FFFFFF,
                        true,
                        preset == null || preset.showClock(),
                        false,
                        true,
                        true,
                        true,
                        false,
                        true,
                        11.0F,
                        3.0F,
                        28.0F,
                        0.0F,
                        16.0F,
                        preset == null ? null : preset.background(),
                        0.72F,
                        preset == null || preset.showWeather(),
                        true,
                        0.95F,
                        -2.0F,
                        -1.0F,
                        -2.0F,
                        false,
                        preset == null ? PidsPresetCatalog.TextOverflowMode.STRETCH : preset.textOverflowMode(),
                        preset == null ? DEFAULT_FONT : preset.font(),
                        presetId);
            }

            return new LayoutProfile(
                    0xEAE7E7E7,
                    0xFFAAAAAA,
                    0xF6FFFFFF,
                    withAlpha(preset != null ? preset.textColor() : 0x000000),
                    0xFF666666,
                    withAlpha(preset != null ? preset.textColor() : 0x000000),
                    withAlpha(preset != null ? preset.textColor() : 0x000000),
                    0x88666666,
                    0xFF2C6FBB,
                    0xFFD6D6D6,
                    withAlpha(preset != null ? preset.textColor() : 0x000000),
                    0x22FFFFFF,
                    true,
                    preset == null || preset.showClock(),
                    false,
                    preset == null || preset.topPadding(),
                    true,
                    preset == null || !preset.hidePlatform(),
                    false,
                    true,
                    preset != null && !preset.topPadding() ? 9.0F : 11.0F,
                    3.0F,
                    28.0F,
                    0.0F,
                    16.0F,
                    preset == null ? null : preset.background(),
                    0.72F,
                    preset == null || preset.showWeather(),
                    true,
                    0.95F,
                    -2.0F,
                    -1.0F,
                    -2.0F,
                    false,
                    preset == null ? PidsPresetCatalog.TextOverflowMode.STRETCH : preset.textOverflowMode(),
                    preset == null ? DEFAULT_FONT : preset.font(),
                    presetId);
        }

        private boolean isPresetRowHidden(int rowIndex) {
            PidsPresetCatalog.PresetDefinition preset = PidsPresetCatalog.getPreset(presetId);
            if (preset != null && preset.isRowHidden(rowIndex)) {
                return true;
            }
            return presetId.startsWith("door_cls_") && rowIndex < 3;
        }
    }

    private static boolean isNativeMvpScriptRenderer(String presetId, PidsPresetCatalog.PresetDefinition preset) {
        return "pids_1a".equals(presetId) || preset != null && preset.usesNativeMvpRenderer();
    }

    private static int withAlpha(int rgb) {
        return 0xFF000000 | rgb;
    }

    private record RowDisplay(String text, boolean renderingCustomMessage) {
    }
}
