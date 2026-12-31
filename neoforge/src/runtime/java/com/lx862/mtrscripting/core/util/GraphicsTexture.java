package com.lx862.mtrscripting.core.util;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.mod.MTRScriptingMod;
import com.mojang.blaze3d.platform.NativeImage;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.Closeable;
import java.util.UUID;

@SuppressWarnings("unused")
public class GraphicsTexture implements Closeable {
    // Only the client thread touches Minecraft texture state.
    private DynamicTexture dynamicTexture;
    private volatile boolean closed;
    public final ResourceLocation identifier;

    public final BufferedImage bufferedImage;
    public final Graphics2D graphics;

    public final int width, height;

    public GraphicsTexture(int width, int height) {
        this.width = width;
        this.height = height;
        this.identifier = MTRScriptingMod.id("dynamic/graphics/" + UUID.randomUUID());
        bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        graphics = bufferedImage.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
        Minecraft.getInstance().execute(() -> {
            if (closed) return;
            dynamicTexture = new DynamicTexture(width, height, true);
            Minecraft.getInstance().getTextureManager().register(identifier, dynamicTexture);
        });
    }

    @ApiInternal
    public static BufferedImage createArgbBufferedImage(BufferedImage src) {
        BufferedImage newImage = new BufferedImage(src.getWidth(), src.getHeight(), BufferedImage.TYPE_INT_ARGB);
        Graphics2D graphics = newImage.createGraphics();
        graphics.drawImage(src, 0, 0, null);
        graphics.dispose();
        return newImage;
    }

    /**
     * Upload the full image
     */
    public void upload() {
        upload(0, 0, width, height);
    }

    public void upload(int x, int y, int width, int height) {
        upload(x, y, x, y, width, height);
    }

    public void upload(int dstOffsetX, int dstOffsetY, int srcOffsetX, int srcOffsetY, int uploadWidth, int uploadHeight) {
        upload(this.bufferedImage, dstOffsetX, dstOffsetY, srcOffsetX, srcOffsetY, uploadWidth, uploadHeight);
    }

    public void upload(BufferedImage sourceImage, int dstOffsetX, int dstOffsetY, int srcOffsetX, int srcOffsetY, int uploadWidth, int uploadHeight) {
        if (closed) throw new IllegalStateException("Texture is closed");
        if (uploadWidth <= 0 || uploadHeight <= 0 || dstOffsetX < 0 || dstOffsetY < 0 || srcOffsetX < 0 || srcOffsetY < 0
                || dstOffsetX > width - uploadWidth || dstOffsetY > height - uploadHeight
                || srcOffsetX > sourceImage.getWidth() - uploadWidth || srcOffsetY > sourceImage.getHeight() - uploadHeight) {
            throw new IllegalArgumentException("Upload rectangle outside image");
        }
        // Snapshot the requested rectangle before the script draws its next frame.
        int[] pixels = sourceImage.getRGB(srcOffsetX, srcOffsetY, uploadWidth, uploadHeight, null, 0, uploadWidth);
        Minecraft.getInstance().execute(() -> {
            if (closed || dynamicTexture == null) return;
            NativeImage image = dynamicTexture.getPixels();
            if (image == null) return;
            int index = 0;
            for (int y = 0; y < uploadHeight; y++) {
                for (int x = 0; x < uploadWidth; x++) {
                    int argb = pixels[index++];
                    int abgr = (argb & 0xFF00FF00) | ((argb & 255) << 16) | ((argb >>> 16) & 255);
                    image.setPixelRGBA(dstOffsetX + x, dstOffsetY + y, abgr);
                }
            }
            dynamicTexture.bind();
            image.upload(0, dstOffsetX, dstOffsetY, dstOffsetX, dstOffsetY, uploadWidth, uploadHeight,
                    false, false, false, false);
        });
    }

    @Override
    public synchronized void close() {
        if (closed) return;
        closed = true;
        graphics.dispose();
        Minecraft.getInstance().execute(() -> {
            if (dynamicTexture == null) return;
            Minecraft.getInstance().getTextureManager().release(identifier);
            dynamicTexture = null;
        });
    }
}
