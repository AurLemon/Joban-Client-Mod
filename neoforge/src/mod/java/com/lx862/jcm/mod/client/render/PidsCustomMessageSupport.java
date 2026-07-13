package com.lx862.jcm.mod.client.render;

final class PidsCustomMessageSupport {
    private PidsCustomMessageSupport() {
    }

    static String normalize(String value) {
        return value == null ? "" : value;
    }

    static String[] splitForDisplay(String value) {
        String normalized = normalize(value);
        if (normalized.isEmpty()) {
            return new String[0];
        }
        return normalized.split("\\|", -1);
    }
}
