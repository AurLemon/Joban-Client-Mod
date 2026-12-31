package com.lx862.jcm.mod.client.screen;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;

final class PidsNativeScriptSupport {
    private static final Set<String> NATIVE_MVP_SCRIPT_FILES = Set.of("jsblock:scripts/builtin/pids_1a.js");
    private static final Set<String> NATIVE_MVP_SCRIPT_TEXT_SIGNATURES = Set.of(
            loadNormalizedScript("/assets/jsblock/scripts/builtin/pids_1a.js"));

    private PidsNativeScriptSupport() {
    }

    static boolean usesNativeMvpRenderer(List<String> scriptFiles, List<String> scriptTexts) {
        return scriptFiles.size() + scriptTexts.size() == 1
                && (scriptFiles.stream().anyMatch(NATIVE_MVP_SCRIPT_FILES::contains)
                || scriptTexts.stream()
                        .map(PidsNativeScriptSupport::normalizeScriptText)
                        .anyMatch(NATIVE_MVP_SCRIPT_TEXT_SIGNATURES::contains));
    }

    private static String loadNormalizedScript(String resourcePath) {
        try (InputStream inputStream = PidsNativeScriptSupport.class.getResourceAsStream(resourcePath)) {
            if (inputStream == null) {
                throw new IllegalStateException("Missing native compatibility script resource: " + resourcePath);
            }
            return normalizeScriptText(new String(inputStream.readAllBytes(), StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new IllegalStateException("Failed to read native compatibility script resource: " + resourcePath, exception);
        }
    }

    static String normalizeScriptText(String scriptText) {
        return scriptText == null ? "" : scriptText.replaceAll("\\s+", "");
    }
}
