package com.lx862.jcm.mod.client.screen;

import java.util.List;

public record PidsPresetMetadata(
        String id,
        String name,
        List<String> blacklist,
        boolean showClock,
        boolean showWeather,
        boolean topPadding,
        boolean hidePlatform,
        boolean scripted,
        List<String> scriptFiles,
        List<String> scriptTexts,
        String textOverflowMode,
        String font,
        int textColor,
        String background,
        String thumbnail,
        boolean[] hiddenRows,
        boolean builtin) {
    public PidsPresetMetadata {
        blacklist = List.copyOf(blacklist);
        scriptFiles = List.copyOf(scriptFiles);
        scriptTexts = List.copyOf(scriptTexts);
        hiddenRows = hiddenRows.clone();
    }

    public boolean isAllowedFor(String pidsType) {
        return !blacklist.contains(pidsType);
    }

    public String displayName() {
        return scripted ? name + " [script]" : name;
    }

    public boolean usesNativeMvpRenderer() {
        return scripted && PidsNativeScriptSupport.usesNativeMvpRenderer(scriptFiles, scriptTexts);
    }

    public boolean isSupportedInMvp() {
        return !scripted || !scriptFiles.isEmpty() || !scriptTexts.isEmpty();
    }

    public String supportStatusText() {
        if (!scripted) {
            return "Built-in static preset";
        }
        return usesNativeMvpRenderer() ? "Script preset, native compatibility renderer active" : "Script preset";
    }

    public boolean isRowHidden(int rowIndex) {
        return rowIndex >= 0 && rowIndex < hiddenRows.length && hiddenRows[rowIndex];
    }
}
