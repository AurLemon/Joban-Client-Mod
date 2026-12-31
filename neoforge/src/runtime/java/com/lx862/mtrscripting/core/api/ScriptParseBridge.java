package com.lx862.mtrscripting.core.api;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.lib.org.mozilla.javascript.Context;
import com.lx862.mtrscripting.lib.org.mozilla.javascript.Scriptable;
import net.minecraft.resources.ResourceLocation;

import com.lx862.mtrscripting.core.util.ScriptResourceUtil;

@ApiInternal
public final class ScriptParseBridge {
    private ScriptParseBridge() {}

    public static void beginParseScript(Context context, Scriptable scope) {
        ScriptResourceUtil.beginParseScript(context, scope);
    }

    public static void finishParseScript() {
        ScriptResourceUtil.finishParseScript();
    }

    public static void executeScript(Context context, Scriptable scope, ResourceLocation location, String script) {
        ScriptResourceUtil.executeScript(context, scope, location, script);
    }
}
