package com.lx862.mtrscripting.core.integration;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.ClickEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.HoverEvent;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.network.chat.Style;
import net.minecraft.network.chat.TextColor;
import net.minecraft.resources.ResourceLocation;

public class VanillaTextWrapper {
    private final MutableComponent impl;
    private Style style;
    private boolean skipApplyingStyle;

    @ApiInternal
    public VanillaTextWrapper(MutableComponent impl) {
        this.impl = impl;
        this.style = Style.EMPTY;
    }

    public static VanillaTextWrapper literal(String str) {
        return new VanillaTextWrapper(Component.literal(str));
    }

    public static VanillaTextWrapper translatable(String str, Object... placeholders) {
        Object[] adapted = new Object[placeholders.length];
        for (int i = 0; i < placeholders.length; i++) {
            adapted[i] = unwrap(placeholders[i]);
        }
        return new VanillaTextWrapper(Component.translatable(str, adapted));
    }

    public VanillaTextWrapper append(VanillaTextWrapper other) {
        impl.append(other.impl());
        skipApplyingStyle = true;
        return this;
    }

    public VanillaTextWrapper withBold() {
        style = style.withBold(true);
        return this;
    }

    public VanillaTextWrapper withItalic() {
        style = style.withItalic(true);
        return this;
    }

    public VanillaTextWrapper withFont(ResourceLocation id) {
        style = style.withFont(id);
        return this;
    }

    public VanillaTextWrapper withColor(int rgb) {
        style = style.withColor(TextColor.fromRgb(rgb));
        return this;
    }

    public VanillaTextWrapper withColor(String colorName) {
        ChatFormatting chatFormatting = ChatFormatting.getByName(colorName);
        if (chatFormatting == null) {
            throw new IllegalArgumentException("Color " + colorName + " is not a valid text color!");
        }
        style = style.withColor(chatFormatting);
        return this;
    }

    public VanillaTextWrapper clickToCopyText(String content) {
        style = style.withClickEvent(new ClickEvent(ClickEvent.Action.COPY_TO_CLIPBOARD, content));
        return this;
    }

    public VanillaTextWrapper clickToOpenURL(String urlContent) {
        style = style.withClickEvent(new ClickEvent(ClickEvent.Action.OPEN_URL, urlContent));
        return this;
    }

    public VanillaTextWrapper withHoverText(String content) {
        return withHoverText(Component.literal(content));
    }

    public VanillaTextWrapper withHoverText(MutableComponent content) {
        style = style.withHoverEvent(new HoverEvent(HoverEvent.Action.SHOW_TEXT, content));
        return this;
    }

    public String getString() {
        return impl.getString();
    }

    public MutableComponent impl() {
        return skipApplyingStyle ? impl : impl.setStyle(style);
    }

    private static Object unwrap(Object placeholder) {
        if (placeholder instanceof VanillaTextWrapper vanillaTextWrapper) {
            return vanillaTextWrapper.impl();
        }
        return placeholder;
    }
}
