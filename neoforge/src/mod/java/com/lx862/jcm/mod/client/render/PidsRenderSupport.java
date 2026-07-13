package com.lx862.jcm.mod.client.render;

final class PidsRenderSupport {
    private PidsRenderSupport() {
    }

    static String[] splitDisplayValuesPreserveEmpty(String value) {
        if (value == null) {
            return new String[0];
        }
        return value.split("\\|", -1);
    }

    static String[] splitCycleValues(String value) {
        if (value == null) {
            return new String[0];
        }
        return value.split("\\|");
    }

    static String fallback(String value, String fallback) {
        return value == null ? fallback : value;
    }

    static String fallbackNullOnly(String value, String fallback) {
        return value == null ? fallback : value;
    }

    static String joinNonBlank(String first, String second) {
        if (first == null || first.isBlank()) {
            return second == null ? "" : second;
        }
        if (second == null || second.isBlank()) {
            return first;
        }
        return first + " " + second;
    }
}
