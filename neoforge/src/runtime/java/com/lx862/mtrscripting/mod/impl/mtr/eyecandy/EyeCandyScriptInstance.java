package com.lx862.mtrscripting.mod.impl.mtr.eyecandy;

import com.lx862.mtrscripting.core.primitive.ParsedScript;
import com.lx862.mtrscripting.core.primitive.ScriptInstance;
import com.lx862.mtrscripting.core.util.render.ScriptRenderManager;
import com.lx862.mtrscripting.core.util.sound.ScriptSoundManager;
import net.minecraft.client.Minecraft;

import java.util.Objects;

public class EyeCandyScriptInstance extends ScriptInstance<EyecandyBlockEntityWrapper> {
    private final EyecandyBlockEntityWrapper blockEntity;
    private volatile ScriptRenderManager renderManager;
    private final ScriptSoundManager soundManager;

    public EyeCandyScriptInstance(EyeCandyScriptContext context, EyecandyBlockEntityWrapper blockEntity, ParsedScript script) {
        super(context, script);
        this.blockEntity = blockEntity;
        this.soundManager = new ScriptSoundManager();
        this.renderManager = new ScriptRenderManager();
    }

    public void updateRenderer(ScriptRenderManager renderManager) {
        this.renderManager = renderManager.copy();
    }

    public void updateSound(ScriptSoundManager soundManager) {
        this.soundManager.addCallsFrom(soundManager);
    }

    public ScriptSoundManager getSoundManager() {
        return soundManager;
    }

    public ScriptRenderManager getRenderManager() {
        return renderManager;
    }

    public boolean shouldInvalidate() {
        boolean blockEntityRemoved = blockEntity.removed();
        boolean modelChanged = !Objects.equals(blockEntity.getModelId(), getContextObject().getName());
        boolean notInGame = Minecraft.getInstance().level == null;
        return notInGame || blockEntityRemoved || modelChanged;
    }
}
