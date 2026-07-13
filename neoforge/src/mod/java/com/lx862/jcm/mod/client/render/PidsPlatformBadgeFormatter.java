package com.lx862.jcm.mod.client.render;

final class PidsPlatformBadgeFormatter {
    private PidsPlatformBadgeFormatter() {
    }

    static String format(String name) {
        if (name == null || name.isEmpty()) {
            return "?";
        }
        return name;
    }
}
