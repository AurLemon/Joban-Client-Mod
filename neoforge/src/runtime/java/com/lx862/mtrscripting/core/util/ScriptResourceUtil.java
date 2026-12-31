/**
 * MIT License
 *
 * Copyright (c) 2022-present Zbx1425
 *
 * Permission is hereby granted, free of charge, to any person obtaining a copy
 * of this software and associated documentation files (the "Software"), to deal
 * in the Software without restriction, including without limitation the rights
 * to use, copy, modify, merge, publish, distribute, sublicense, and/or sell
 * copies of the Software, and to permit persons to whom the Software is
 * furnished to do so, subject to the following conditions:
 *
 * The above copyright notice and this permission notice shall be included in all
 * copies or substantial portions of the Software.
 *
 * THE SOFTWARE IS PROVIDED "AS IS", WITHOUT WARRANTY OF ANY KIND, EXPRESS OR
 * IMPLIED, INCLUDING BUT NOT LIMITED TO THE WARRANTIES OF MERCHANTABILITY,
 * FITNESS FOR A PARTICULAR PURPOSE AND NONINFRINGEMENT. IN NO EVENT SHALL THE
 * AUTHORS OR COPYRIGHT HOLDERS BE LIABLE FOR ANY CLAIM, DAMAGES OR OTHER
 * LIABILITY, WHETHER IN AN ACTION OF CONTRACT, TORT OR OTHERWISE, ARISING FROM,
 * OUT OF OR IN CONNECTION WITH THE SOFTWARE OR THE USE OR OTHER DEALINGS IN THE
 * SOFTWARE.
 */

package com.lx862.mtrscripting.core.util;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.annotation.ValueNullable;
import com.lx862.mtrscripting.core.api.MTRScriptingAPI;

import com.lx862.mtrscripting.lib.org.mozilla.javascript.Context;
import com.lx862.mtrscripting.lib.org.mozilla.javascript.Scriptable;
import com.lx862.mtrscripting.mod.MTRScriptingMod;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;

import java.awt.*;
import java.awt.font.FontRenderContext;
import java.awt.font.TextAttribute;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.file.FileSystems;
import java.text.AttributedString;
import java.util.Locale;
import java.util.Stack;

@SuppressWarnings("unused")
public class ScriptResourceUtil {
    private static final ThreadLocal<Stack<ResourceLocation>> scriptLocationStack = ThreadLocal.withInitial(Stack::new);
    private static final ThreadLocal<Context> activeContext = new ThreadLocal<>();
    private static final ThreadLocal<Scriptable> activeScope = new ThreadLocal<>();

    private static final FontRenderContext FONT_CONTEXT = new FontRenderContext(new AffineTransform(), true, false);
    private static final ResourceLocation NOTO_SANS_CJK_LOCATION = ResourceLocation.fromNamespaceAndPath("mtr", "font/noto-sans-cjk-tc-medium.otf");
    private static final ResourceLocation NOTO_SANS_LOCATION = ResourceLocation.fromNamespaceAndPath("mtr", "font/noto-sans-semibold.ttf");
    private static final ResourceLocation NOTO_SERIF_LOCATION = ResourceLocation.fromNamespaceAndPath("mtr", "font/noto-serif-cjk-tc-semibold.ttf");
    private static Font NOTO_SANS_CACHE;
    private static Font NOTO_SANS_CJK_CACHE;
    private static Font NOTO_SERIF_CACHE;

    @ApiInternal
    public static void beginParseScript(Context context, Scriptable scope) {
        if(activeContext.get() != null || activeScope.get() != null) throw new IllegalStateException("Must call finishParseScript() before beginParseScript()!");
        activeContext.set(context);
        activeScope.set(scope);
    }

    @ApiInternal
    public static void finishParseScript() {
        activeContext.remove();
        activeScope.remove();
        scriptLocationStack.remove();
    }

    @ApiInternal
    public static void executeScript(Context rhinoCtx, Scriptable scope, ResourceLocation scriptLocation, String script) {
        scriptLocationStack.get().push(scriptLocation);
        try {
            rhinoCtx.evaluateString(scope, script, scriptLocation.getNamespace() + ":" + scriptLocation.getPath(), 1, null);
        } finally {
            scriptLocationStack.get().pop();
        }
    }

    public static void includeScript(Object pathOrIdentifier) {
        if (activeContext.get() == null) throw new RuntimeException(
            "Cannot use include() in Runtime Stage, as all scripts has been parsed and finalized at this point!"
        );
        ResourceLocation identifier;
        if (pathOrIdentifier instanceof ResourceLocation) {
            identifier = (ResourceLocation) pathOrIdentifier;
        } else {
            identifier = idRelative(pathOrIdentifier.toString());
        }
        DataReaderJS scriptFile = read(identifier);
        if(scriptFile == null) throw new IllegalStateException(String.format("Failed to include script %s:%s as it is not found.", identifier.getNamespace(), identifier.getPath()));
        executeScript(activeContext.get(), activeScope.get(), identifier, scriptFile.asString());
    }

    public static void print(@ValueNullable Object... objs) {
        StringBuilder sb = new StringBuilder();
        if(objs == null) {
            sb.append("null");
        } else {
            for(Object obj : objs) {
                sb.append(obj);
            }
        }
        ConsoleJS.log(sb.toString());
    }

    @Deprecated
    public static Object manager() {
        return null;
    }

    public static ResourceLocation identifier(String textForm) {
        return id(textForm);
    }

    public static ResourceLocation id(String textForm) {
        return ResourceLocation.parse(textForm);
    }

    public static ResourceLocation idRelative(String textForm) {
        return idr(textForm);
    }

    public static ResourceLocation idr(String textForm) {
        if (scriptLocationStack.get().empty()) throw new RuntimeException(
                "Cannot use idr/idRelative in functions."
        );
        ResourceLocation id = scriptLocationStack.get().peek();
        return resolveRelativePath(id, textForm);
    }

    @Deprecated
    public static @ValueNullable InputStream readStream(ResourceLocation identifier) throws IOException {
        DataReaderJS dataReader = read(identifier);
        if(dataReader != null) {
            return dataReader.asInputStream();
        } else {
            return null;
        }
    }

    @Deprecated
    public static @ValueNullable String readString(ResourceLocation identifier) {
        DataReaderJS dataReader = read(identifier);
        if(dataReader == null) return null;
        return dataReader.asString();
    }

    @Deprecated
    public static @ValueNullable BufferedImage readBufferedImage(ResourceLocation id) {
        DataReaderJS dataReader = read(id);
        if(dataReader == null) return null;
        return dataReader.asBufferedImage();
    }

    @Deprecated
    public static @ValueNullable Font readFont(ResourceLocation id) {
        DataReaderJS dataReader = read(id);
        if(dataReader == null) return null;
        return dataReader.asFont();
    }

    public static @ValueNullable DataReaderJS read(ResourceLocation identifier) {
        // HACK: MC Mappings always uses a callback for the InputStream and auto-closes it after, so we can't pass it around later on
        // For now, we just save the full file bytes, then wrap it in another ByteArrayInputStream...
        try (InputStream inputStream = Minecraft.getInstance().getResourceManager().open(identifier)) {
            byte[] fileBytes = inputStream.readAllBytes();
            return new DataReaderJS(() -> new ByteArrayInputStream(fileBytes));
        } catch (IOException e) {
            MTRScriptingMod.LOGGER.error("[JCM Scripting] Error while reading data {}", identifier, e);
            return null;
        }
    }

    public static boolean exist(ResourceLocation id) {
        return Minecraft.getInstance().getResourceManager().getResource(id).isPresent();
    }

    public static boolean hasSystemFont(String fontName) {
        GraphicsEnvironment ge = GraphicsEnvironment.getLocalGraphicsEnvironment();
        for(String fontFamily : ge.getAvailableFontFamilyNames()) {
            if(fontName.equals(fontFamily)) return true;
        }
        return false;
    }

    public static Font getSystemFont(String fontName) {
        if(fontName.equals("Noto Sans")) {
            Font cjkFont = getSystemFont("Noto Sans CJK TC Medium");
            if (cjkFont == null) {
                return getSystemFont("Noto Sans SemiBold");
            }
            return cjkFont;
        } else if(fontName.equals("Noto Serif")) {
            if(NOTO_SERIF_CACHE == null) {
                try {
                    NOTO_SERIF_CACHE = readFont(NOTO_SERIF_LOCATION);
                } catch (Exception ex) {
                    MTRScriptingMod.LOGGER.error("[JCM Scripting] Failed loading font", ex);
                    return null;
                }
            }
            return NOTO_SERIF_CACHE;
        } else if(fontName.equals("Noto Sans CJK TC Medium")) {
            if(NOTO_SANS_CJK_CACHE == null) {
                try {
                    NOTO_SANS_CJK_CACHE = readFont(NOTO_SANS_CJK_LOCATION);
                } catch (Exception ex) {
                    MTRScriptingMod.LOGGER.error("[JCM Scripting] Failed to load font", ex);
                }
            }
            return NOTO_SANS_CJK_CACHE;
        } else if(fontName.equals("Noto Sans SemiBold")) {
            if(NOTO_SANS_CACHE == null) {
                try {
                    NOTO_SANS_CACHE = readFont(NOTO_SANS_LOCATION);
                } catch (Exception ex) {
                    MTRScriptingMod.LOGGER.error("[JCM Scripting] Failed to load font", ex);
                }
            }
            return NOTO_SANS_CACHE;
        } else {
            return new Font(fontName, Font.PLAIN, 1);
        }
    }

    public static FontRenderContext getFontRenderContext() {
        return FONT_CONTEXT;
    }

    public static AttributedString ensureStrFonts(String text, Font primaryFont, Font... fallbackFonts) {
        AttributedString result = new AttributedString(text);
        if (text.isEmpty()) return result;
        result.addAttribute(TextAttribute.FONT, primaryFont, 0, text.length());
        for (int characterIndex = 0; characterIndex < text.length(); characterIndex++) {
            final char character = text.charAt(characterIndex);
            if (!primaryFont.canDisplay(character)) {
                Font defaultFont = null;
                for(final Font testFont : fallbackFonts) {
                    if (testFont.canDisplay(character)) {
                        defaultFont = testFont;
                        break;
                    }
                }
                // Still no hope, find all system fonts...
                for (final Font testFont : GraphicsEnvironment.getLocalGraphicsEnvironment().getAllFonts()) {
                    if (testFont.canDisplay(character)) {
                        defaultFont = testFont;
                        break;
                    }
                }
                final Font newFont = (defaultFont == null ? new Font(null) : defaultFont).deriveFont(primaryFont.getStyle(), primaryFont.getSize2D());
                result.addAttribute(TextAttribute.FONT, newFont, characterIndex, characterIndex + 1);
            }
        }
        return result;
    }

    public static String getAddonVersion(String modId) {
        return MTRScriptingAPI.getAddonVersion(modId);
    }

    @Deprecated
    public static String getMTRVersion() {
        return getAddonVersion("mtr"); // This assumes MTR have registered the version
    }

    @Deprecated
    public static String getNTEVersion() {
        return "0.5.2+" + resolveMinecraftVersion(); // Hardcoded for backward compat
    }

    @Deprecated
    public static int getNTEVersionInt() {
        return 502; // Hardcoded for backward compat
    }

    @Deprecated
    public static int getNTEProtoVersion() {
        return 2; // Hardcoded for backward compat
    }

    private static ResourceLocation resolveRelativePath(ResourceLocation baseFile, String relative) {
        String result = relative.toLowerCase(Locale.ROOT).replace('\\', '/');
        if (result.contains(":")) {
            result = result.replaceAll("[^a-z0-9/.:_-]", "_");
            return ResourceLocation.parse(result);
        } else {
            result = result.replaceAll("[^a-z0-9/._-]", "_");
            if (result.endsWith(".jpg") || result.endsWith(".bmp") || result.endsWith(".tga")) {
                String var10000 = result.substring(0, result.length() - 4);
                result = var10000 + ".png";
            }

            return ResourceLocation.fromNamespaceAndPath(baseFile.getNamespace(), FileSystems.getDefault().getPath(baseFile.getPath()).resolveSibling(result).normalize().toString().replace('\\', '/'));
        }
    }

    private static String resolveMinecraftVersion() {
        try {
            Class<?> jcmClass = Class.forName("com.lx862.jcm.mod.JCM");
            Object buildMetadata = jcmClass.getField("buildMetadata").get(null);
            Object version = buildMetadata.getClass().getField("minecraftVersion").get(buildMetadata);
            return version instanceof String str ? str : "unknown";
        } catch (ReflectiveOperationException ignored) {
            return "unknown";
        }
    }
}
