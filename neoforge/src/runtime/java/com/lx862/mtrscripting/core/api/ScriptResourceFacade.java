package com.lx862.mtrscripting.core.api;

import com.lx862.mtrscripting.core.annotation.ApiInternal;

import java.lang.reflect.Method;

@ApiInternal
public final class ScriptResourceFacade {
    private static final String SCRIPT_RESOURCE_UTIL_CLASS = "com.lx862.mtrscripting.core.util.ScriptResourceUtil";
    private static final String CONSOLE_JS_CLASS = "com.lx862.mtrscripting.core.util.ConsoleJS";

    private ScriptResourceFacade() {
    }

    public static void includeScript(Object pathOrIdentifier) {
        invokeScriptResourceUtil("includeScript", new Class<?>[]{Object.class}, pathOrIdentifier);
    }

    public static void print(Object... objs) {
        if (invokeScriptResourceUtil("print", new Class<?>[]{Object[].class}, new Object[]{objs}) != null) {
            return;
        }

        StringBuilder builder = new StringBuilder();
        if (objs == null) {
            builder.append("null");
        } else {
            for (Object obj : objs) {
                builder.append(obj);
            }
        }
        logToConsole(builder.toString());
    }

    public static Object newConsole() {
        try {
            Class<?> consoleClass = Class.forName(CONSOLE_JS_CLASS);
            return consoleClass.getConstructor().newInstance();
        } catch (ReflectiveOperationException ignored) {
            return new Object();
        }
    }

    public static Object newBackgroundWorker() {
        try {
            Class<?> workerClass = Class.forName("com.lx862.mtrscripting.core.util.BackgroundWorkerJS");
            return workerClass.getConstructor().newInstance();
        } catch (ReflectiveOperationException ignored) {
            return new Object();
        }
    }

    public static void resetBackgroundWorker(Object backgroundWorker) {
        if (backgroundWorker == null) {
            return;
        }
        try {
            Method resetMethod = backgroundWorker.getClass().getMethod("reset");
            resetMethod.invoke(backgroundWorker);
        } catch (ReflectiveOperationException ignored) {
        }
    }

    public static void initMinecraftParticleData() {
        try {
            Class<?> clazz = Class.forName("com.lx862.mtrscripting.core.integration.MinecraftParticleData");
            clazz.getMethod("init").invoke(null);
        } catch (ReflectiveOperationException ignored) {
        }
    }

    public static Class<?> loadClass(String className) {
        try {
            return Class.forName(className);
        } catch (ClassNotFoundException ignored) {
            return null;
        }
    }

    private static Object invokeScriptResourceUtil(String methodName, Class<?>[] parameterTypes, Object... args) {
        try {
            Class<?> utilClass = Class.forName(SCRIPT_RESOURCE_UTIL_CLASS);
            Method method = utilClass.getMethod(methodName, parameterTypes);
            return method.invoke(null, args);
        } catch (ReflectiveOperationException ignored) {
            return null;
        }
    }

    private static void logToConsole(String message) {
        try {
            Class<?> consoleClass = Class.forName(CONSOLE_JS_CLASS);
            Method logMethod = consoleClass.getMethod("log", String[].class);
            logMethod.invoke(null, (Object) new String[]{message});
        } catch (ReflectiveOperationException ignored) {
        }
    }
}
