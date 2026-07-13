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
    private static final JsonParser JSON_PARSER = new JsonParser();
    private static final String MTR_MOD_ID = "mtr";
    private static final String NTE_MOD_ID = "nte";

    private static final Map<String, ParsedScript> vehicleScripts = new HashMap<>();
    private static final Map<String, ParsedScript> eyecandyScripts = new HashMap<>();
    private static final Map<String, String> vehicleScriptIds = new HashMap<>();
    private static final Map<String, String> eyecandyScriptIds = new HashMap<>();

    private static final List<String> vehicleScriptsForPrefetching = new ObjectArrayList<>();
    private static final List<String> vehiclesWithDisplayCubeHidden = new ObjectArrayList<>();

    public static void reload() {
        MTRScriptingMod.LOGGER.info("[MTR Scripting via JCM] Loading MTR Vehicle/Eyecandy scripts...");
        eyecandyScripts.clear();
        vehicleScripts.clear();
        vehicleScriptIds.clear();
        eyecandyScriptIds.clear();
        vehiclesWithDisplayCubeHidden.clear();
        vehicleScriptsForPrefetching.clear();
        VehicleDataCache.clearData();

        if (ScriptConfigAccess.skipScriptParsing()) {
            MTRScriptingMod.LOGGER.info("[MTR Scripting via JCM] Scripting has been disabled, not parsing any script.");
        } else {
            ConsoleJS consoleJS = new ConsoleJS();
            if (ScriptConfigAccess.scriptDebugMode()) {
                consoleJS.time("MTR Script Load Time");
            }
            readNteEyecandy();
            readMtrCustomResources(false);
            readMtrCustomResources(true);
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
                    final JsonObject rootObject = JSON_PARSER.parse(isp).getAsJsonObject();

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
                            final JsonObject entryObject = entry.getValue().getAsJsonObject();

                            ParsedScript ps = tryParseScript(id, "eyecandy", "Block", entryObject, false, false);
                            if (ps != null) {
                                eyecandyScriptIds.put(id, id);
                                eyecandyScripts.put(id, ps);
                            }
                        }
                    }
                } catch (Exception e) {
                    logError("parsing NTE Eyecandy scripts", e);
                }
            });
    }

    private static void readMtrCustomResources(boolean pendingMigration) {
        final String resourcePath = (pendingMigration ? CustomResourceLoader.CUSTOM_RESOURCES_PENDING_MIGRATION_ID : CustomResourceLoader.CUSTOM_RESOURCES_ID) + ".json";
        List<Resource> resources = Minecraft.getInstance().getResourceManager().getResourceStack(ResourceLocation.fromNamespaceAndPath(MTR_MOD_ID, resourcePath));
        for (Resource resource : resources) {
            try (InputStream inputStream = resource.open();
                 InputStreamReader isp = new InputStreamReader(inputStream, StandardCharsets.UTF_8)) {
                final JsonObject rootObject = JSON_PARSER.parse(isp).getAsJsonObject();
                final boolean isVehicleLegacyResource = rootObject.has("custom_trains"); // Whether train format are in MTR 3
                final JsonElement vehicleElement = isVehicleLegacyResource ? rootObject.get("custom_trains") : rootObject.get("vehicles");
                final JsonElement objectsElement = rootObject.get("objects");
                VehicleScriptResourceHelper.VehicleScriptResourceIndex resourceIndex =
                        VehicleScriptResourceHelper.parseMtr4VehicleResources(rootObject);

                if(vehicleElement != null) {
                    if(isVehicleLegacyResource) { // MTR 3
                        final JsonObject vehicleObject = vehicleElement.getAsJsonObject();
                        for (Map.Entry<String, JsonElement> map : vehicleObject.entrySet()) {
                            String baseId = "mtr_custom_train_" + map.getKey();
                            try {
                                JsonObject vehicleResource = map.getValue().getAsJsonObject();
                                if(vehicleResource.has("script_id")) { // Referencing a (presumably already-parsed) script entry defined in MTR 4 format
                                    String scriptIdOverride = vehicleResource.get("script_id").getAsString();
                                    vehicleScriptIds.put(baseId + "_cab_1", scriptIdOverride);
                                    vehicleScriptIds.put(baseId + "_cab_2", scriptIdOverride);
                                    vehicleScriptIds.put(baseId + "_cab_3", scriptIdOverride);
                                    vehicleScriptIds.put(baseId + "_trailer", scriptIdOverride);
                                } else {
                                    ParsedScript parsedScript = tryParseScript(baseId, "vehicle", "Vehicle", vehicleResource, false, true);
                                    if (parsedScript != null) {
                                        vehicleScripts.put(baseId, parsedScript);
                                        vehicleScriptsForPrefetching.add(baseId);
                                        vehicleScriptIds.put(baseId + "_cab_1", baseId);
                                        vehicleScriptIds.put(baseId + "_cab_2", baseId);
                                        vehicleScriptIds.put(baseId + "_cab_3", baseId);
                                        vehicleScriptIds.put(baseId + "_trailer", baseId);
                                    }
                                }

                                // Allow hiding display cube, so scripts can render their own, even with MTR's built-in model
                                boolean shouldHideDisplayCube = vehicleResource.has("hide_display_cube") && vehicleResource.get("hide_display_cube").getAsBoolean();
                                if(shouldHideDisplayCube) {
                                    vehiclesWithDisplayCubeHidden.add(baseId + "_cab_1");
                                    vehiclesWithDisplayCubeHidden.add(baseId + "_cab_2");
                                    vehiclesWithDisplayCubeHidden.add(baseId + "_cab_3");
                                    vehiclesWithDisplayCubeHidden.add(baseId + "_trailer");
                                }
                            } catch (Exception e) {
                                logError("parsing legacy vehicle script '" + baseId + "' in mtr_custom_resources.json", e);
                            }
                        }
                    } else { // MTR 4
                        vehicleScriptIds.putAll(resourceIndex.vehicleScriptIds());
                        vehiclesWithDisplayCubeHidden.addAll(resourceIndex.vehiclesWithHiddenDisplayParts());
                    }
                }

                if (!isVehicleLegacyResource) {
                    parseMtr4VehicleScripts(rootObject, resourceIndex);
                }

                // Validation
                for(Map.Entry<String, String> vehicleEntry : vehicleScriptIds.entrySet()) {
                    String entryId = vehicleEntry.getKey();
                    String scriptEntryId = vehicleEntry.getValue();

                    if(!vehicleScripts.containsKey(scriptEntryId)) {
                        MTRScriptingMod.LOGGER.warn("[MTR Scripting via JCM] Vehicle script \"{}\" is either missing or failed to load! (Used by vehicle {})", scriptEntryId, entryId);
                    }
                }

                // Parse MTR 4 Eyecandy
                if(objectsElement != null) { // Only MTR 4 specifies eyecandy in mtr_custom_resources
                    final JsonElement scriptsElement = rootObject.get("objectScripts");
                    JsonArray eyecandyObjects = objectsElement.getAsJsonArray();
                    for(JsonElement jsonElement : eyecandyObjects) {
                        final JsonObject entryObject = jsonElement.getAsJsonObject();
                        final String id = entryObject.get("id").getAsString();
                        if(entryObject.has("scriptId")) { // For MTR 4, we put all scripting related fields into a sub-entry
                            String scriptId = entryObject.get("scriptId").getAsString();
                            eyecandyScriptIds.put(id, scriptId);
                        }
                    }

                    if(scriptsElement != null) {
                        JsonArray scriptArray = scriptsElement.getAsJsonArray();
                        for(JsonElement entryElement : scriptArray) {
                            JsonObject scriptObject = entryElement.getAsJsonObject();
                            String scriptEntryId = scriptObject.get("id").getAsString();
                            boolean entryReferenced = eyecandyScriptIds.values().stream().anyMatch(e -> e.equals(scriptEntryId));

                            if(entryReferenced) {
                                ParsedScript parsedScript = tryParseScript(scriptEntryId, "eyecandy", "Block", scriptObject, true, false);
                                if(parsedScript != null) eyecandyScripts.put(scriptEntryId, parsedScript);
                            } else {
                                MTRScriptingMod.LOGGER.warn("[MTR Scripting via JCM] Skip parsing eyecandy scripts \"{}\", which is not referenced by any eyecandy object!", scriptEntryId);
                            }
                        }
                    }

                    // Validation
                    for(Map.Entry<String, String> scriptEntry : eyecandyScriptIds.entrySet()) {
                        String entryId = scriptEntry.getKey();
                        String scriptEntryId = scriptEntry.getValue();

                        if(!eyecandyScripts.containsKey(scriptEntryId)) {
                            MTRScriptingMod.LOGGER.warn("[MTR Scripting via JCM] Eyecandy script \"{}\" is either missing or failed to load! (Used by entry {})", scriptEntryId, entryId);
                        }
                    }
                }
            } catch (Exception e) {
                logError("parsing scripts in mtr_custom_resources.json", e);
            }
        }
    }

    private static void parseMtr4VehicleScripts(JsonObject rootObject, VehicleScriptResourceHelper.VehicleScriptResourceIndex resourceIndex) {
        final JsonElement scriptsElement = rootObject.get("vehicleScripts");
        vehicleScriptIds.putAll(resourceIndex.vehicleScriptIds());
        vehiclesWithDisplayCubeHidden.addAll(resourceIndex.vehiclesWithHiddenDisplayParts());

        if (scriptsElement == null) {
            return;
        }

        JsonArray scriptArray = scriptsElement.getAsJsonArray();
        for (JsonElement entryElement : scriptArray) {
            JsonObject scriptObject = entryElement.getAsJsonObject();
            String scriptEntryId = scriptObject.get("id").getAsString();
            if (resourceIndex.shouldParseScript(scriptEntryId)) {
                ParsedScript parsedScript = tryParseScript(scriptEntryId, "vehicle", "Vehicle", scriptObject, true, false);
                if (parsedScript != null) {
                    vehicleScripts.put(scriptEntryId, parsedScript);
                    if (resourceIndex.shouldPrefetchData(scriptEntryId)) {
                        vehicleScriptsForPrefetching.add(scriptEntryId);
                    }
                }
            } else {
                MTRScriptingMod.LOGGER.warn("[MTR Scripting via JCM] Skip parsing vehicle scripts \"{}\", which is not referenced by any vehicle!", scriptEntryId);
            }
        }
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
                ResourceLocation scriptLocationSource = MTRScriptingMod.id("internal/script_input/" + scriptType + "/" + id);
                scripts.add(new ScriptContent(scriptLocationSource, "const SCRIPT_INPUT = " + str + ";"));
            }

            if(jsonObject.has(scriptTextsKey)) {
                JsonArray scriptTextArray = jsonObject.get(scriptTextsKey).getAsJsonArray();
                for(int i = 0; i < scriptTextArray.size(); i++) {
                    ResourceLocation scriptLocationSource = MTRScriptingMod.id("internal/script_texts/" + scriptType + "/" + id + "/line" + i);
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
