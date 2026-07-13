package com.lx862.jcm.mod.client.screen;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public final class PidsPresetMetadataParser {
    private static final String LEGACY_SCRIPT_FILES_KEY = "scriptFiles";
    private static final String MTR4_SCRIPT_FILES_KEY = "scriptLocations";
    private static final String LEGACY_SCRIPT_TEXTS_KEY = "scriptTexts";
    private static final String MTR4_SCRIPT_TEXTS_KEY = "prependExpressions";

    private PidsPresetMetadataParser() {
    }

    public static List<PidsPresetMetadata> parse(String json) {
        return parseAll(List.of(json));
    }

    public static List<PidsPresetMetadata> parseAll(Iterable<String> jsonEntries) {
        Map<String, PidsPresetMetadata> presetsById = new LinkedHashMap<>();

        for (String jsonEntry : jsonEntries) {
            JsonObject rootObject = JsonParser.parseString(jsonEntry).getAsJsonObject();
            JsonArray presetArray = rootObject.getAsJsonArray("pids_images");
            if (presetArray == null) {
                continue;
            }

            presetArray.forEach(element -> {
                PidsPresetMetadata preset = parsePreset(element.getAsJsonObject());
                presetsById.put(preset.id(), preset);
            });
        }

        return new ArrayList<>(presetsById.values());
    }

    private static PidsPresetMetadata parsePreset(JsonObject presetObject) {
        String id = presetObject.get("id").getAsString();
        String name = presetObject.has("name") ? presetObject.get("name").getAsString() : id;
        List<String> blacklist = new ArrayList<>();
        if (presetObject.has("blacklist")) {
            presetObject.getAsJsonArray("blacklist").forEach(element -> blacklist.add(element.getAsString()));
        }

        boolean showClock = presetObject.has("showClock") && presetObject.get("showClock").getAsBoolean();
        boolean showWeather = presetObject.has("showWeather") && presetObject.get("showWeather").getAsBoolean();
        boolean topPadding = !presetObject.has("topPadding") || presetObject.get("topPadding").getAsBoolean();
        boolean hidePlatform = presetObject.has("hidePlatform") && presetObject.get("hidePlatform").getAsBoolean();
        boolean scripted = hasScriptFiles(presetObject) || hasScriptTexts(presetObject);
        List<String> scriptFiles = new ArrayList<>();
        List<String> scriptTexts = new ArrayList<>();
        readScriptFiles(presetObject, scriptFiles);
        readScriptTexts(presetObject, scriptTexts);
        String textOverflowMode = presetObject.has("textOverflowMode") ? presetObject.get("textOverflowMode").getAsString() : "STRETCH";
        String font = presetObject.has("fonts") ? presetObject.get("fonts").getAsString() : "mtr:mtr";
        int textColor = presetObject.has("color") ? (int) Long.parseLong(presetObject.get("color").getAsString(), 16) : 0x000000;
        String background = presetObject.has("background") ? presetObject.get("background").getAsString() : null;
        String thumbnail = presetObject.has("thumbnail") ? presetObject.get("thumbnail").getAsString() : background;

        boolean[] hiddenRows = new boolean[0];
        if (presetObject.has("hideRow")) {
            JsonArray hideRowArray = presetObject.getAsJsonArray("hideRow");
            hiddenRows = new boolean[hideRowArray.size()];
            for (int i = 0; i < hideRowArray.size(); i++) {
                hiddenRows[i] = hideRowArray.get(i).getAsBoolean();
            }
        }

        return new PidsPresetMetadata(id, name, blacklist, showClock, showWeather, topPadding, hidePlatform, scripted, scriptFiles, scriptTexts, textOverflowMode, font, textColor, background, thumbnail, hiddenRows);
    }

    private static boolean hasScriptFiles(JsonObject presetObject) {
        return presetObject.has(LEGACY_SCRIPT_FILES_KEY) || presetObject.has(MTR4_SCRIPT_FILES_KEY);
    }

    private static void readScriptFiles(JsonObject presetObject, List<String> scriptFiles) {
        if (presetObject.has(LEGACY_SCRIPT_FILES_KEY)) {
            presetObject.getAsJsonArray(LEGACY_SCRIPT_FILES_KEY).forEach(element -> scriptFiles.add(element.getAsString()));
        }
        if (presetObject.has(MTR4_SCRIPT_FILES_KEY)) {
            presetObject.getAsJsonArray(MTR4_SCRIPT_FILES_KEY).forEach(element -> scriptFiles.add(element.getAsString()));
        }
    }

    private static boolean hasScriptTexts(JsonObject presetObject) {
        return presetObject.has(LEGACY_SCRIPT_TEXTS_KEY) || presetObject.has(MTR4_SCRIPT_TEXTS_KEY);
    }

    private static void readScriptTexts(JsonObject presetObject, List<String> scriptTexts) {
        if (presetObject.has(LEGACY_SCRIPT_TEXTS_KEY)) {
            presetObject.getAsJsonArray(LEGACY_SCRIPT_TEXTS_KEY).forEach(element -> scriptTexts.add(element.getAsString()));
        }
        if (presetObject.has(MTR4_SCRIPT_TEXTS_KEY)) {
            presetObject.getAsJsonArray(MTR4_SCRIPT_TEXTS_KEY).forEach(element -> scriptTexts.add(element.getAsString()));
        }
    }
}
