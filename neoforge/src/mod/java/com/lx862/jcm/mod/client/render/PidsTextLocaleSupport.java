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
}
