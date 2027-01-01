package com.lx862.jcm.mod.scripting.pids;

import com.lx862.mtrscripting.mod.impl.mtr.MTRScriptContext;
import com.lx862.mtrscripting.core.util.sound.ScriptSoundManager;
import com.lx862.mtrscripting.core.util.render.ScriptRenderManager;
import java.util.ArrayList;
import java.util.List;

public final class PIDSScriptContext extends MTRScriptContext {
    private final ScriptRenderManager renderer = new ScriptRenderManager(this::draw);
    public ScriptRenderManager getRenderManager() { return renderer; }
    public ScriptRenderManager renderManager() { return renderer; }

    private final ScriptSoundManager sounds = new ScriptSoundManager();
    final ScriptSoundManager readySounds = new ScriptSoundManager();

    public ScriptSoundManager getSoundManager() { return sounds; }
    public ScriptSoundManager soundManager() { return sounds; }

    private final List<PIDSDrawCall.Command> pending = new ArrayList<>();
    record Frame(List<PIDSDrawCall.Command> commands, ScriptRenderManager renderer) {}
    private volatile Frame frame = new Frame(List.of(), new ScriptRenderManager());
    private boolean auto = true;
    private int nextOrder;
    private double step = 0.0002;

    PIDSScriptContext(String name) { super(name); }

    public void setAutoZOrdering(boolean enabled) { auto = enabled; }
    public void setZOrderStep(double step) { this.step = step; }

    private PIDSWrapper panel;

    void setPanel(PIDSWrapper panel) { this.panel = panel; }

    public PIDSComponent parseComponent(String json) { return PIDSComponent.parse(json); }

    public void draw(Object object) {
        if (object instanceof PIDSComponent component) {
            object = component.resolve(panel);
            if (object == null) return;
        }
        if (!(object instanceof PIDSDrawCall<?> call)) throw new IllegalArgumentException("Expected a PIDS draw call");
        int order = call.zOrderOverride < 0 ? nextOrder : call.zOrderOverride;
        pending.add(call.capture(auto ? (float) (-order * step * 96) : 0));
        if (auto) nextOrder++;
    }

    Frame frame() { return frame; }

    void publish() {
        readySounds.addCallsFrom(sounds);
        frame = new Frame(List.copyOf(pending), renderer.copy());
        resetForNextRun();
    }

    @Override
    public void resetForNextRun() {
        renderer.reset();
        pending.clear();
        nextOrder = 0;
        sounds.reset();
    }
}
