package com.lx862.mtrscripting.mod.resource;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.lx862.jcm.mod.shared.vehicle.VehicleScriptResourceHelper;
import com.lx862.mtrscripting.mod.impl.mtr.MTRContentScripting;
import com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleDataCache;
import com.lx862.mtrscripting.core.api.ScriptConfigAccess;
import com.lx862.mtrscripting.core.primitive.ParsedScript;
import com.lx862.mtrscripting.core.primitive.ScriptContent;
import com.lx862.mtrscripting.mod.MTRScriptingMod;
import com.lx862.mtrscripting.core.util.ConsoleJS;
import org.apache.commons.io.FilenameUtils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import org.mtr.libraries.it.unimi.dsi.fastutil.objects.ObjectArrayList;
import org.mtr.client.CustomResourceLoader;

import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class MTRContentResourceManager {
    private static final String MTR_MOD_ID = "mtr";
    private static final String NTE_MOD_ID = "nte";

    private static final Map<String, ParsedScript> vehicleScripts = new HashMap<>();
    private static final Map<String, ParsedScript> eyecandyScripts = new HashMap<>();
    private static final Map<String, String> vehicleScriptIds = new HashMap<>();
    private static final Map<String, String> eyecandyScriptIds = new HashMap<>();

    private static final Map<String, String> fetchModes = new HashMap<>();
    private static final List<String> vehicleScriptsForPrefetching = new ObjectArrayList<>();
    private static final List<String> vehiclesWithDisplayCubeHidden = new ObjectArrayList<>();

    public static void reload() {
        MTRScriptingMod.LOGGER.info("[MTR Scripting via JCM] Loading MTR Vehicle/Eyecandy scripts...");
        com.lx862.mtrscripting.core.util.model.ModelManagerJS.reset();
        eyecandyScripts.clear();
        vehicleScripts.clear();
        vehicleScriptIds.clear();
        eyecandyScriptIds.clear();
        vehiclesWithDisplayCubeHidden.clear();
        vehicleScriptsForPrefetching.clear();
        fetchModes.clear();
        VehicleDataCache.clearData();

        if (ScriptConfigAccess.skipScriptParsing()) {
            MTRScriptingMod.LOGGER.info("[MTR Scripting via JCM] Scripting has been disabled, not parsing any script.");
        } else {
            ConsoleJS consoleJS = new ConsoleJS();
            if (ScriptConfigAccess.scriptDebugMode()) {
                consoleJS.time("MTR Script Load Time");
            }
            readNteEyecandy();
            // An object and its referenced script may be supplied by different packs.
            var vehicles = new java.util.LinkedHashMap<String, JsonObject>();
            var objects = new java.util.LinkedHashMap<String, JsonObject>();
            readMtrCustomResources(false, vehicles, objects);
            readMtrCustomResources(true, vehicles, objects);
            parseReferencedScripts(vehicles, vehicleScriptIds, vehicleScripts, true);
            parseReferencedScripts(objects, eyecandyScriptIds, eyecandyScripts, false);
            if (ScriptConfigAccess.scriptDebugMode()) {
                consoleJS.timeEnd("MTR Script Load Time");
            }
        }
    }

    /**
     * Read legacy script entry in MTR-NTE (for MTR 3)
     */
    private static void readNteEyecandy() {
        Minecraft.getInstance().getResourceManager().listResources("eyecandies",
                identifier -> identifier.getNamespace().equals(NTE_MOD_ID) && identifier.getPath().endsWith(".json"))
            .forEach((identifier, resource) -> {
                try (InputStream inputStream = resource.open();
                     InputStreamReader isp = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                    final JsonObject rootObject = JsonParser.parseReader(isp).getAsJsonObject();

                    if (rootObject.has("model")) {
                        String id = FilenameUtils.getBaseName(identifier.getPath());
                        ParsedScript ps = tryParseScript(id, "eyecandy", "Block", rootObject, false, false);
                        if (ps != null) {
                            eyecandyScriptIds.put(id, id);
                            eyecandyScripts.put(id, ps);
                        }
                    } else {
                        for (Map.Entry<String, JsonElement> entry : rootObject.entrySet()) {
                            final String id = entry.getKey();
                            try {
                                var script = tryParseScript(id, "eyecandy", "Block", entry.getValue().getAsJsonObject(), false, false);
                                if (script != null) {
                                    eyecandyScriptIds.put(id, id);
                                    eyecandyScripts.put(id, script);
                                }
                            } catch (RuntimeException error) {
                                logError("reading NTE object " + id, error);
                            }
                        }
                    }
                } catch (Exception e) {
                    logError("parsing NTE Eyecandy scripts", e);
                }
            });
    }

    private static void readMtrCustomResources(boolean pendingMigration, Map<String, JsonObject> vehicles,
            Map<String, JsonObject> objects) {
        final String resourcePath = (pendingMigration ? CustomResourceLoader.CUSTOM_RESOURCES_PENDING_MIGRATION_ID : CustomResourceLoader.CUSTOM_RESOURCES_ID) + ".json";
        List<Resource> resources = Minecraft.getInstance().getResourceManager().getResourceStack(ResourceLocation.fromNamespaceAndPath(MTR_MOD_ID, resourcePath));
        for (Resource resource : resources) {
            try (InputStream inputStream = resource.open();
                 InputStreamReader isp = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                final JsonObject rootObject = JsonParser.parseReader(isp).getAsJsonObject();
                if (rootObject.has("custom_trains") && rootObject.get("custom_trains").isJsonObject()) {
                    rootObject.getAsJsonObject("custom_trains").entrySet().forEach(entry -> {
                        String id = "mtr_custom_train_" + entry.getKey();
                        try {
                            JsonObject legacy = new JsonObject();
                            legacy.add(entry.getKey(), entry.getValue());
                            JsonObject single = new JsonObject();
                            single.add("custom_trains", legacy);
                            indexVehicles(single);
                            JsonObject data = entry.getValue().getAsJsonObject();
                            if (!data.has("script_id")) {
                                boolean snake = data.has("script_files") || data.has("script_texts");
                                var script = tryParseScript(id, "vehicle", "Vehicle", data, false, snake);
                                if (script != null) {
                                    vehicleScripts.put(id, script);
                                    vehicleScriptsForPrefetching.add(id);
                                }
                            }
                        } catch (RuntimeException error) {
                            logError("parsing legacy vehicle " + id, error);
                        }
                    });
                }
                readEntries(rootObject, "vehicles", (id, entry) -> {
                    JsonArray array = new JsonArray();
                    array.add(entry);
                    JsonObject single = new JsonObject();
                    single.add("vehicles", array);
                    indexVehicles(single);
                });
                readEntries(rootObject, "objects", (id, entry) -> {
                    if (entry.has("scriptId")) eyecandyScriptIds.put(id, entry.get("scriptId").getAsString());
                });
                readEntries(rootObject, "vehicleScripts", vehicles::put);
                readEntries(rootObject, "objectScripts", objects::put);
            } catch (Exception error) {
                logError("parsing scripts from " + resource.sourcePackId(), error);
            }
        }
    }

    private static void indexVehicles(JsonObject root) {
        var index = VehicleScriptResourceHelper.parseMtr4VehicleResources(root);
        vehicleScriptIds.putAll(index.vehicleScriptIds());
        vehiclesWithDisplayCubeHidden.addAll(index.vehiclesWithHiddenDisplayParts());
    }

    private static void readEntries(JsonObject root, String field, java.util.function.BiConsumer<String, JsonObject> consumer) {
        if (!root.has(field) || !root.get(field).isJsonArray()) return;
        for (JsonElement element : root.getAsJsonArray(field)) {
            try {
                JsonObject entry = element.getAsJsonObject();
                consumer.accept(entry.get("id").getAsString(), entry);
            } catch (RuntimeException error) {
                logError("reading " + field + " entry", error);
            }
        }
    }

    private static void parseReferencedScripts(Map<String, JsonObject> definitions, Map<String, String> mappings,
            Map<String, ParsedScript> output, boolean vehicle) {
        var referenced = new java.util.HashSet<>(mappings.values());
        definitions.forEach((id, data) -> {
            try {
                if (!referenced.contains(id) && !(data.has("forceLoad") && data.get("forceLoad").getAsBoolean())) return;
                boolean prefetch = vehicle && !(data.has("skipDataPrefetching") && data.get("skipDataPrefetching").getAsBoolean());
                String mode = vehicle && data.has("dataFetchMode")
                        ? com.lx862.mtrscripting.mod.impl.mtr.vehicle.VehicleScriptContext.DataFetchMode.valueOf(data.get("dataFetchMode").getAsString()).name()
                        : null;
                ParsedScript script = tryParseScript(id, vehicle ? "vehicle" : "eyecandy",
                        vehicle ? "Vehicle" : "Block", data, true, false);
                if (script != null) {
                    output.put(id, script);
                    if (mode != null) fetchModes.put(id, mode);
                    if (prefetch) vehicleScriptsForPrefetching.add(id);
                }
            } catch (RuntimeException error) {
                logError("reading script " + id, error);
            }
        });
        mappings.forEach((id, script) -> {
            if (!output.containsKey(script)) MTRScriptingMod.LOGGER.warn("Missing script {} for {}", script, id);
        });
    }

    private static ParsedScript tryParseScript(String id, String scriptType, String contextName, JsonObject jsonObject, boolean isParsingMTR4, boolean useSnakeCase) {
        final List<ScriptContent> scripts = new ObjectArrayList<>();
        final String scriptFilesKey = isParsingMTR4 ? "scriptLocations" : useSnakeCase ? "script_files" : "scriptFiles";
        final String scriptTextsKey = isParsingMTR4 ? "prependExpressions" : useSnakeCase ? "script_texts" : "scriptTexts";
        final String scriptInputKey = isParsingMTR4 ? "input" : "scriptInput";

        if (jsonObject.has(scriptFilesKey) || jsonObject.has(scriptTextsKey)) {
            // Parse script input and pass to the script
            if(jsonObject.has(scriptInputKey)) {
                String str = jsonObject.get(scriptInputKey).toString();
                ResourceLocation scriptLocationSource = MTRScriptingMod.id("internal/script_input/" + scriptType + "/" + Integer.toUnsignedString(id.hashCode()));
                scripts.add(new ScriptContent(scriptLocationSource, "const SCRIPT_INPUT = " + str + ";"));
            }

            if(jsonObject.has(scriptTextsKey)) {
                JsonArray scriptTextArray = jsonObject.get(scriptTextsKey).getAsJsonArray();
                for(int i = 0; i < scriptTextArray.size(); i++) {
                    ResourceLocation scriptLocationSource = MTRScriptingMod.id("internal/script_texts/" + scriptType + "/" + Integer.toUnsignedString(id.hashCode()) + "/line" + i);
                    String scriptText = scriptTextArray.get(i).getAsString();
                    scripts.add(new ScriptContent(scriptLocationSource, scriptText));
                }
            }

            if(jsonObject.has(scriptFilesKey)) {
                JsonArray scriptFilesArray = jsonObject.get(scriptFilesKey).getAsJsonArray();
                for(int i = 0; i < scriptFilesArray.size(); i++) {
                    ResourceLocation scriptLocationSource = ResourceLocation.parse(scriptFilesArray.get(i).getAsString());
                    String scriptText = readResourceText(scriptLocationSource);
                    if(scriptText == null || scriptText.isEmpty()) {
                        MTRScriptingMod.LOGGER.warn("[MTR Scripting via JCM] Script {}:{} is missing (or empty)!", scriptLocationSource.getNamespace(), scriptLocationSource.getPath());
                        continue;
                    }

                    scripts.add(new ScriptContent(scriptLocationSource, scriptText));
                }
            }
        }

        try {
            return scripts.isEmpty() ? null : MTRContentScripting.getScriptManager().parseScript(id + " (" + scriptType + ")", contextName, scripts);
        } catch (Exception e) {
            logError("parsing " + scriptType + " script with id " + id, e);
            return null;
        }
    }

    public static ParsedScript getEyecandyScript(String modelId) {
        return eyecandyScripts.get(eyecandyScriptIds.getOrDefault(modelId, modelId));
    }

    public static ParsedScript getVehicleScript(String scriptEntryId) {
        return vehicleScripts.get(scriptEntryId);
    }

    public static boolean hasVehicleScript(String scriptEntryId) {
        return vehicleScripts.containsKey(scriptEntryId);
    }

    public static int getVehicleScriptCount() {
        return vehicleScripts.size();
    }

    public static int getEyecandyScriptCount() {
        return eyecandyScripts.size();
    }

    public static int getVehicleScriptMappingCount() {
        return vehicleScriptIds.size();
    }

    public static int getEyecandyScriptMappingCount() {
        return eyecandyScriptIds.size();
    }

    public static String getVehicleScriptEntryId(String str) {
        return vehicleScriptIds.getOrDefault(str, str);
    }

    public static boolean shouldHideDisplayParts(String vehicleId) {
        return vehiclesWithDisplayCubeHidden.contains(vehicleId);
    }

    public static String fetchMode(String scriptId) {
        return fetchModes.get(scriptId);
    }

    public static boolean shouldPrefetchVehicleData(String vehicleScriptId) {
        return vehicleScriptsForPrefetching.contains(vehicleScriptId);
    }

    private static void logError(String action, Exception e) {
        if (ScriptConfigAccess.scriptDebugMode()) {
            MTRScriptingMod.LOGGER.error("[MTR] Error while {}!", action, e);
            if (Minecraft.getInstance().player != null) {
                Minecraft.getInstance().player.displayClientMessage(Component.literal("[MTR] Error while " + action + "!").withStyle(ChatFormatting.RED), false);
                Minecraft.getInstance().player.displayClientMessage(Component.literal("See Console for details.").withStyle(ChatFormatting.RED), false);
            }
        } else {
            MTRScriptingMod.LOGGER.error("[MTR] Error while {}: {}", action, e.getMessage());
            MTRScriptingMod.LOGGER.error("(Enable debug mode to see more information)");
        }
    }

    private static String readResourceText(ResourceLocation resourceLocation) {
        try (InputStream inputStream = Minecraft.getInstance().getResourceManager().open(resourceLocation)) {
            return new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException ignored) {
            return null;
        }
    }
}
