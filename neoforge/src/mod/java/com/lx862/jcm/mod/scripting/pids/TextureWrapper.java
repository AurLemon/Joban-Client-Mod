package com.lx862.jcm.mod.scripting.pids;

import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.client.renderer.RenderType;
import org.mtr.render.MoreRenderLayers;

public class TextureWrapper extends PIDSDrawCall<TextureWrapper> {
    private String renderLayer = "LIGHT_2";
    protected ResourceLocation textureId;
    protected int color;
    protected boolean naturalLight = false;
    protected float u1;
    protected float v1;
    protected float u2;
    protected float v2;

    protected TextureWrapper() {
        super(20, 20);
        this.textureId = null;
        this.color = 0xFFFFFFFF;
        this.u1 = 0;
        this.v1 = 0;
        this.u2 = 1;
        this.v2 = 1;
    }

    public static TextureWrapper create() {
        return new TextureWrapper();
    }

    public static TextureWrapper create(String comment) {
        return create();
    }

    public TextureWrapper texture(String id) {
        return texture(ResourceLocation.parse(id));
    }

    public TextureWrapper texture(ResourceLocation id) {
        this.textureId = id;
        return this;
    }

    public TextureWrapper color(int color) {
        this.color = color;
        return this;
    }

    public TextureWrapper uv(float u1, float v1, float u2, float v2) {
        this.u1 = u1;
        this.v1 = v1;
        this.u2 = u2;
        this.v2 = v2;
        return this;
    }

    public TextureWrapper uv(float u2, float v2) {
        this.u1 = 0;
        this.v1 = 0;
        this.u2 = u2;
        this.v2 = v2;
        return this;
    }

    public TextureWrapper naturalLight() {
        this.naturalLight = true;
        return this;
    }

    public TextureWrapper renderType(String name) {
        if (name.equals("LINES")) throw new IllegalArgumentException("Textures require a quad layer");
        if (!name.equals("TEXT")) org.mtr.render.QueuedRenderLayer.valueOf(name);
        renderLayer = name;
        return this;
    }

    @Override
    TextureWrapper self() { return this; }

    @Override
    public void validate() {
        if (textureId == null) throw new IllegalArgumentException("Missing texture");
    }

    @Override
    Command snapshot(float depth) {
        validate();
        String layer = renderLayer;
        ResourceLocation texture = textureId;
        float left = (float) x, right = (float) (x + w), top = (float) y, bottom = (float) (y + h);
        float minU = u1, maxU = u2, minV = v1, maxV = v2;
        int tint = (color >>> 24) == 0 ? color | 0xFF000000 : color;
        boolean natural = naturalLight;
        return (font, matrix, buffers, light) -> {
            var vertices = buffers.getBuffer(switch (layer) {
                case "EXTERIOR_TRANSLUCENT" -> MoreRenderLayers.getExteriorTranslucent(texture);
                case "INTERIOR_TRANSLUCENT" -> MoreRenderLayers.getInteriorTranslucent(texture);
                case "LIGHT_TRANSLUCENT" -> MoreRenderLayers.getLight(texture, true);
                case "EXTERIOR" -> MoreRenderLayers.getExterior(texture);
                case "INTERIOR" -> MoreRenderLayers.getInterior(texture);
                case "LIGHT" -> MoreRenderLayers.getLight(texture, false);
                case "LIGHT_2" -> MoreRenderLayers.getLight2(texture);
                case "TEXT" -> RenderType.text(texture);
                default -> throw new IllegalArgumentException("Unsupported PIDS layer " + layer);
            });
            int packed = natural ? light : LightTexture.FULL_BRIGHT;
            vertices.addVertex(matrix, left, bottom, depth).setColor(tint).setUv(minU, maxV).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packed).setNormal(0, 0, -1);
            vertices.addVertex(matrix, right, bottom, depth).setColor(tint).setUv(maxU, maxV).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packed).setNormal(0, 0, -1);
            vertices.addVertex(matrix, right, top, depth).setColor(tint).setUv(maxU, minV).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packed).setNormal(0, 0, -1);
            vertices.addVertex(matrix, left, top, depth).setColor(tint).setUv(minU, minV).setOverlay(OverlayTexture.NO_OVERLAY).setLight(packed).setNormal(0, 0, -1);
        };
    }
}
