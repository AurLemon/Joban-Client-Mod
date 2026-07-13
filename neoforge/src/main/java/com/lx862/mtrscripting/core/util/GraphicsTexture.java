package com.lx862.mtrscripting.core.util;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.mod.MTRScriptingMod;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.lwjgl.opengl.GL33;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.awt.image.DataBufferInt;
import java.io.Closeable;
import java.util.UUID;

@SuppressWarnings("unused")
public class GraphicsTexture implements Closeable {
    private final DynamicTexture dynamicTexture;
    public final ResourceLocation identifier;

    public final BufferedImage bufferedImage;
    public final Graphics2D graphics;

    public final int width, height;

    public GraphicsTexture(int width, int height) {
        this.width = width;
        this.height = height;
        this.dynamicTexture = new DynamicTexture(width, height, false);
        this.identifier = MTRScriptingMod.id(String.format("dynamic/graphics/%s", UUID.randomUUID()));

        Minecraft.getInstance().execute(() -> {
            int prevTextureBinding = GL33.glGetInteger(GL33.GL_TEXTURE_BINDING_2D);
            this.dynamicTexture.bind();
            GL33.glTexParameteriv(GL33.GL_TEXTURE_2D, GL33.GL_TEXTURE_SWIZZLE_RGBA,
                    new int[] { GL33.GL_BLUE, GL33.GL_GREEN, GL33.GL_RED, GL33.GL_ALPHA });
            GL33.glBindTexture(GL33.GL_TEXTURE_2D, prevTextureBinding);
            Minecraft.getInstance().getTextureManager().register(identifier, this.dynamicTexture);
        });
        bufferedImage = new BufferedImage(width, height, BufferedImage.TYPE_INT_ARGB);
        graphics = bufferedImage.createGraphics();
        graphics.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        graphics.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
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
        copyBuffer(this.bufferedImage, this.dynamicTexture, 0, 0, 0, 0, this.width, this.height, this.width, this.height, this.width, this.height);
        RenderSystem.recordRenderCall(dynamicTexture::upload);
    }

    public void upload(int x, int y, int width, int height) {
        upload(x, y, x, y, width, height);
    }

    public void upload(int dstOffsetX, int dstOffsetY, int srcOffsetX, int srcOffsetY, int uploadWidth, int uploadHeight) {
        upload(this.bufferedImage, dstOffsetX, dstOffsetY, srcOffsetX, srcOffsetY, uploadWidth, uploadHeight);
    }

    public void upload(BufferedImage sourceImage, int dstOffsetX, int dstOffsetY, int srcOffsetX, int srcOffsetY, int uploadWidth, int uploadHeight) {
        int srcImgWidth = sourceImage.getWidth();
        int srcImgHeight = sourceImage.getHeight();
        if(dstOffsetX + uploadWidth > this.width) {
            throw new IllegalArgumentException("Destination offsetX + width should not be larger than the destination image size! Have you subtracted width from offset?");
        }
        if(dstOffsetY + uploadHeight > this.height) {
            throw new IllegalArgumentException("Destination offsetY + height should not be larger than the destination image size! Have you subtracted height from offset?");
        }
        if (srcOffsetX + uploadWidth > srcImgWidth) {
            throw new IllegalArgumentException("Source offsetX + width should not be larger than the source image size!");
        }
        if (srcOffsetY + uploadHeight > srcImgHeight) {
            throw new IllegalArgumentException("Source offsetY + height should not be larger than the source image size!");
        }
        copyBuffer(sourceImage, this.dynamicTexture, dstOffsetX, dstOffsetY, srcOffsetX, srcOffsetY, uploadWidth, uploadHeight, this.width, this.height, srcImgWidth, srcImgHeight);
        RenderSystem.recordRenderCall(() -> {
            NativeImage nativeImage = dynamicTexture.getPixels();
            if(nativeImage != null) {
                dynamicTexture.bind();
                nativeImage.upload(0, dstOffsetX, dstOffsetY, dstOffsetX, dstOffsetY, uploadWidth, uploadHeight, false, false, false, false);
            }
        });
    }

    private static void copyBuffer(
            BufferedImage source,
            DynamicTexture destination,
            int dstX, int dstY,
            int srcX, int srcY,
            int width, int height,
            int dstImgWidth, int dstImgHeight,
            int srcImgWidth, int srcImgHeight
    ) {
        int[] sourceData = ((DataBufferInt)source.getRaster().getDataBuffer()).getData();
        NativeImage destImg = destination.getPixels();
        if (destImg == null) {
            throw new IllegalStateException("Dynamic texture pixels are unavailable");
        }
        int srcPixelStart = srcY * srcImgWidth + srcX;
        int dstPixelStart = dstY * dstImgWidth + dstX;
        for(int i = 0; i < height; i++) {
            for (int j = 0; j < width; j++) {
                int srcPixel = sourceData[srcPixelStart + j];
                destImg.setPixelRGBA((dstPixelStart + j) % dstImgWidth, (dstPixelStart + j) / dstImgWidth, srcPixel);
            }
            srcPixelStart += srcImgWidth;  // To next line
            dstPixelStart += dstImgWidth;  // To next line
        }
    }

    @Override
    public void close() {
        Minecraft.getInstance().execute(() -> {
            Minecraft.getInstance().getTextureManager().release(identifier);
        });
        dynamicTexture.close();
        graphics.dispose();
    }
}
