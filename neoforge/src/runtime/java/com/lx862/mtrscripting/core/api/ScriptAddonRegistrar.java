package com.lx862.mtrscripting.core.api;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.lib.org.mozilla.javascript.NativeJavaClass;
import com.lx862.mtrscripting.lib.org.mozilla.javascript.Scriptable;

@ApiInternal
public final class ScriptAddonRegistrar {
    private ScriptAddonRegistrar() {
    }

    public static void registerMtrBindings(Scriptable scriptable) {
        putClass(scriptable, "MTRClientData", "org.mtr.client.MinecraftClientData");
        putClass(scriptable, "TextUtil", "com.lx862.mtrscripting.mod.impl.mtr.util.TextUtil");
        putClass(scriptable, "MTRUtil", "com.lx862.mtrscripting.mod.impl.mtr.MTRUtil");
    }

    public static void registerPidsBindings(Scriptable scope) {
        putClass(scope, "Text", "com.lx862.jcm.mod.scripting.pids.TextWrapper");
        putClass(scope, "Texture", "com.lx862.jcm.mod.scripting.pids.TextureWrapper");
    }

    private static void putClass(Scriptable scriptable, String name, String className) {
        Class<?> clazz = ScriptResourceFacade.loadClass(className);
        if (clazz != null) {
            scriptable.put(name, scriptable, new NativeJavaClass(scriptable, clazz));
        }
    }
}
