package com.lx862.mtrscripting.core.api;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.lib.org.mozilla.javascript.Context;
import com.lx862.mtrscripting.lib.org.mozilla.javascript.Scriptable;
import net.minecraft.resources.ResourceLocation;

import java.lang.reflect.Constructor;
import java.lang.reflect.Method;

@ApiInternal
public final class ScriptParseBridge {
    private static final String SCRIPT_RESOURCE_UTIL_CLASS = "com.lx862.mtrscripting.core.util.ScriptResourceUtil";

    private ScriptParseBridge() {
    }

    public static void beginParseScript(Context context, Scriptable scope) {
        invokeNoThrow("beginParseScript", new Class<?>[]{Context.class, Scriptable.class}, context, scope);
    }

    public static void finishParseScript() {
        invokeNoThrow("finishParseScript", new Class<?>[0]);
    }

    public static void executeScript(Context context, Scriptable scope, ResourceLocation location, String script) {
        try {
            Class<?> utilClass = Class.forName(SCRIPT_RESOURCE_UTIL_CLASS);
            for (Method method : utilClass.getMethods()) {
                if (!method.getName().equals("executeScript") || method.getParameterCount() != 4) {
                    continue;
                }

                Object locationArg = adaptLocation(method.getParameterTypes()[2], location);
                if (locationArg == null) {
                    continue;
                }

                method.invoke(null, context, scope, locationArg, script);
                return;
            }
        } catch (ReflectiveOperationException ignored) {
        }

        context.evaluateString(scope, script, location.toString(), 1, null);
    }

    private static Object invokeNoThrow(String methodName, Class<?>[] parameterTypes, Object... args) {
        try {
            Class<?> utilClass = Class.forName(SCRIPT_RESOURCE_UTIL_CLASS);
            Method method = utilClass.getMethod(methodName, parameterTypes);
            return method.invoke(null, args);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static Object adaptLocation(Class<?> locationType, ResourceLocation location) {
        if (locationType.isInstance(location)) {
            return location;
        }

        try {
            if (locationType.getName().equals("org.mtr.mapping.holder.Identifier")) {
                Constructor<?> constructor = locationType.getConstructor(String.class);
                return constructor.newInstance(location.toString());
            }
        } catch (ReflectiveOperationException ignored) {
        }

        return null;
    }
}
