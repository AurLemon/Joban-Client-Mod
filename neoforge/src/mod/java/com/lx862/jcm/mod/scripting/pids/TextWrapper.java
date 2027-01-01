package com.lx862.jcm.mod.scripting.pids;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class TextWrapper extends PIDSDrawCall<TextWrapper> {
    private net.minecraft.client.gui.Font.DisplayMode displayMode = net.minecraft.client.gui.Font.DisplayMode.NORMAL;
    protected String textContent;
    protected ResourceLocation fontId;
    protected boolean shadow;
    protected boolean styleItalic;
    protected boolean styleBold;
    protected double scale;
    protected int overflowMode;
    protected int alignment;
    protected int color;
    protected double lineHeight;
    protected double marqueeProgressOverride;
    protected double marqueeDurationOverride;
    protected boolean naturalLight;

    protected TextWrapper() {
        super(100, 25);
        this.alignment = -1;
        this.scale = 1;
        this.lineHeight = 1;
        this.marqueeDurationOverride = -1;
        this.marqueeProgressOverride = -1;
        this.fontId = ResourceLocation.parse("mtr:mtr");
    }

    public static TextWrapper create() {
        return new TextWrapper();
    }

    public static TextWrapper create(String comment) {
        return create();
    }

    public TextWrapper text(String str) {
        this.textContent = str;
        return this;
    }

    public TextWrapper scale(double i) {
        this.scale = i;
        return this;
    }

    public TextWrapper leftAlign() {
        this.alignment = -1;
        return this;
    }

    public TextWrapper centerAlign() {
        this.alignment = 0;
        return this;
    }

    public TextWrapper rightAlign() {
        this.alignment = 1;
        return this;
    }

    public TextWrapper shadowed() {
        this.shadow = true;
        return this;
    }

    public TextWrapper stretchXY() {
        this.overflowMode = 1;
        return this;
    }

    public TextWrapper scaleXY() {
        this.overflowMode = 2;
        return this;
    }

    public TextWrapper wrapText() {
        this.overflowMode = 3;
        return this;
    }

    public TextWrapper lineHeight(double lineHeightFactor) {
        this.lineHeight = lineHeightFactor;
        return this;
    }

    public TextWrapper marquee() {
        return marquee(-1);
    }

    public TextWrapper marquee(double durationTickOverride) {
        this.overflowMode = 4;
        this.marqueeDurationOverride = durationTickOverride;
        return this;
    }

    public TextWrapper withMarqueeProgress(double marqueeProgressOverride) {
        this.marqueeProgressOverride = marqueeProgressOverride;
        return this;
    }

    public TextWrapper fontMC() {
        this.fontId = null;
        return this;
    }

    public TextWrapper font(String fontId) {
        return font(ResourceLocation.parse(fontId));
    }

    public TextWrapper font(ResourceLocation fontId) {
        this.fontId = fontId;
        return this;
    }

    public TextWrapper italic() {
        this.styleItalic = true;
        return this;
    }

    public TextWrapper bold() {
        this.styleBold = true;
        return this;
    }

    public TextWrapper color(int color) {
        this.color = color;
        return this;
    }

    public TextWrapper naturalLight() {
        this.naturalLight = true;
        return this;
    }

    public TextWrapper renderType(String name) {
        displayMode = switch (name) {
            // Accept legacy layer names without disabling depth testing on world signs.
            case "TEXT", "NORMAL", "TEXT_SEE_THROUGH", "SEE_THROUGH" -> net.minecraft.client.gui.Font.DisplayMode.NORMAL;
            case "POLYGON_OFFSET" -> net.minecraft.client.gui.Font.DisplayMode.POLYGON_OFFSET;
            default -> {
                // Upstream accepted queued MTR layer names. Fonts are now drawn directly.
                org.mtr.render.QueuedRenderLayer.valueOf(name);
                yield net.minecraft.client.gui.Font.DisplayMode.NORMAL;
            }
        };
        return this;
    }

    @Override
    TextWrapper self() { return this; }

    @Override
    public void validate() {
        if (textContent == null) throw new IllegalArgumentException("Missing text");
    }

    @Override
    Command snapshot(float depth) {
        validate();
        var layer = displayMode;
        var style = net.minecraft.network.chat.Style.EMPTY.withBold(styleBold).withItalic(styleItalic).withFont(fontId);
        var text = net.minecraft.network.chat.Component.literal(textContent).setStyle(style);
        float left = (float) x, top = (float) y, width = (float) w, height = (float) h;
        float factor = (float) scale, spacing = (float) lineHeight;
        int mode = overflowMode, align = alignment, tint = color;
        boolean natural = naturalLight, shadowed = shadow;
        double progress = marqueeProgressOverride, duration = marqueeDurationOverride;
        return (font, matrix, buffers, light) -> {
            if (width <= 0 || height <= 0 || factor <= 0) return;
            Matrix4f local = new Matrix4f(matrix).translate(left, top, depth).scale(factor, factor, 1);
            int size = font.width(text);
            float sx = Math.min(1, width / Math.max(1, size)), sy = Math.min(1, height / font.lineHeight);
            if (mode == 1) local.scale(sx, sy, 1);
            if (mode == 2) {
                float fit = Math.min(sx, sy);
                local.translate(0, (height - font.lineHeight * fit) / 2, 0).scale(fit, fit, 1);
            }
            if (mode == 4 && size > width) {
                // The script API specifies seconds. Slide the complete label across the viewport once per cycle.
                String content = text.getString();
                double cycleTicks = duration > 0 ? duration * 20 : content.length() * 10.0;
                double phase = progress >= 0 ? Math.min(1, progress)
                        : net.minecraft.client.Minecraft.getInstance().level.getGameTime() % cycleTicks / cycleTicks;
                float origin = width - (float) ((width + size) * phase);
                var splitter = font.getSplitter();
                if (origin < 0) {
                    content = splitter.plainTailByWidth(content, (int) (size + origin), style);
                    origin += size - font.width(net.minecraft.network.chat.Component.literal(content).setStyle(style));
                }
                String visible = splitter.plainHeadByWidth(content, (int) (width - origin), style);
                if (!visible.isEmpty()) {
                    var label = net.minecraft.network.chat.Component.literal(visible).setStyle(style);
                    font.drawInBatch(label.getVisualOrderText(), origin, 0, tint, shadowed, local, buffers,
                            layer, 0, natural ? light : LightTexture.FULL_BRIGHT);
                }
                return;
            }
            var lines = mode == 3 ? font.split(text, Math.max(1, (int) width)) : java.util.List.of(text.getVisualOrderText());
            float baseline = 0;
            for (var line : lines) {
                float origin = -font.width(line) * (align + 1) / 2F;
                font.drawInBatch(line, origin, baseline, tint, shadowed, local, buffers,
                        layer, 0, natural ? light : LightTexture.FULL_BRIGHT);
                baseline += spacing * font.lineHeight;
            }
        };
    }
}
