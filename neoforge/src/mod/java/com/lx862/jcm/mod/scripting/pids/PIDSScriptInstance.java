package com.lx862.jcm.mod.scripting.pids;

import com.lx862.jcm.mod.block.entity.PIDSBlockEntity;
import com.lx862.mtrscripting.core.primitive.ParsedScript;
import com.lx862.mtrscripting.core.primitive.ScriptInstance;

final class PIDSScriptInstance extends ScriptInstance<PIDSWrapper> {
    final PIDSBlockEntity entity;
    final String preset;
    final PIDSScriptContext context;

    PIDSScriptInstance(PIDSBlockEntity entity, ParsedScript script) {
        super(new PIDSScriptContext(entity.getPresetId()), script);
        this.entity = entity;
        preset = entity.getPresetId();
        context = (PIDSScriptContext) getContextObject();
    }

    @Override
    public boolean shouldInvalidate() {
        return entity.isRemoved() || !preset.equals(entity.getPresetId());
    }

    void dispose() {
        getScript().invokeDisposeFunctions(this, context::resetForNextRun);
    }
}
