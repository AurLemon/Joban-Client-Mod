package com.lx862.mtrscripting.mod.impl.mtr;

import com.lx862.mtrscripting.core.api.AbstractScriptContext;

import java.lang.reflect.Field;
import java.lang.reflect.Method;

public abstract class MTRScriptContext extends AbstractScriptContext {

    public MTRScriptContext(String name) {
        super(name);
    }

    public boolean debugModeEnabled() {
        try {
            Class<?> configClass = Class.forName("com.lx862.jcm.mod.config.JCMClientConfig");
            Field instanceField = configClass.getField("INSTANCE");
            Object instance = instanceField.get(null);
            Object scripting = configClass.getField("scripting").get(instance);
            Object scriptDebugMode = scripting.getClass().getField("scriptDebugMode").get(scripting);
            Method valueMethod = scriptDebugMode.getClass().getMethod("value");
            Object value = valueMethod.invoke(scriptDebugMode);
            return value instanceof Boolean bool && bool;
        } catch (ReflectiveOperationException ignored) {
            return false;
        }
    }
}
