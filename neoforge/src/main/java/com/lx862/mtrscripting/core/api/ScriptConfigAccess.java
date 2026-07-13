package com.lx862.mtrscripting.core.api;

import com.lx862.mtrscripting.core.annotation.ApiInternal;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

@ApiInternal
public final class ScriptConfigAccess {
    private static final String JCM_CLIENT_CONFIG_CLASS = "com.lx862.jcm.mod.config.JCMClientConfig";

    private ScriptConfigAccess() {
    }

    public static boolean scriptRestrictionsDisabled() {
        return getBoolean("scripting", "disableScriptRestrictions");
    }

    public static boolean skipScriptParsing() {
        return getBoolean("scripting", "skipScriptParsing");
    }

    public static boolean scriptDebugMode() {
        return getBoolean("scripting", "scriptDebugMode");
    }

    public static boolean debugMode() {
        return getBoolean(null, "debugMode");
    }

    private static boolean getBoolean(String sectionFieldName, String trackedValueFieldName) {
        try {
            Class<?> configClass = Class.forName(JCM_CLIENT_CONFIG_CLASS);
            Field instanceField = configClass.getField("INSTANCE");
            Object instance = instanceField.get(null);
            Object target = instance;
            if (sectionFieldName != null) {
                target = configClass.getField(sectionFieldName).get(instance);
            }
            Object trackedValue = target.getClass().getField(trackedValueFieldName).get(target);
            Method valueMethod = trackedValue.getClass().getMethod("value");
            Object value = valueMethod.invoke(trackedValue);
            return value instanceof Boolean bool && bool;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
