package com.lx862.jcm.mod.client.render;

import org.mtr.data.IGui;

final class PidsTextLocaleSupport {
    private PidsTextLocaleSupport() {
    }

    static boolean isCjk(String text) {
        if (text == null || text.isBlank()) {
            return false;
        }
        return IGui.isCjk(text);
    }

    static boolean useSimplifiedChinese() {
        String languageCode = getLanguageCode();
        if (languageCode == null) {
            return false;
        }
        return "zh_cn".equalsIgnoreCase(languageCode) || "zh_sg".equalsIgnoreCase(languageCode);
    }

    private static String getLanguageCode() {
        try {
            Class<?> minecraftClass = Class.forName("net.minecraft.client.Minecraft");
            Object minecraft = minecraftClass.getMethod("getInstance").invoke(null);
            if (minecraft == null) {
                return null;
            }
            Object options = minecraftClass.getField("options").get(minecraft);
            if (options == null) {
                return null;
            }
            Object languageCode = options.getClass().getField("languageCode").get(options);
            return languageCode instanceof String string ? string : null;
        } catch (ReflectiveOperationException | LinkageError ignored) {
            return null;
        }
    }
}
