package com.lx862.mtrscripting.core.util.sound;

import com.lx862.mtrscripting.core.util.ScriptVector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;

import java.util.ArrayList;
import java.util.List;

public class ScriptSoundManager {
    private final List<SoundCall> soundCalls;

    public ScriptSoundManager() {
        this(new ArrayList<>());
    }

    private ScriptSoundManager(List<SoundCall> soundCalls) {
        this.soundCalls = soundCalls;
    }

    public void playLocalSound(ResourceLocation id, float volume, float pitch) {
        queue(new NonPositionedSoundCall(id, volume, pitch));
    }

    public void playSound(ResourceLocation id, ScriptVector3f pos, float volume, float pitch) {
        queue(new PositionedSoundCall(id, pos.x(), pos.y(), pos.z(), volume, pitch));
    }

    public void playLocalSound(ResourceLocation id, float volume, float pitch, String category) {
        queue(new NonPositionedSoundCall(id, volume, pitch, category));
    }

    public void playSound(ResourceLocation id, ScriptVector3f pos, float volume, float pitch, String category) {
        queue(new PositionedSoundCall(id, pos.x(), pos.y(), pos.z(), volume, pitch, category));
    }

    public void play(TickableSoundInstanceJS soundInstance) {
        if(soundInstance.isInstanceInUse()) return; // Don't allow playing twice

        soundInstance.setInstanceInUse(true);
        Minecraft.getInstance().submit(() -> {
            Minecraft.getInstance().getSoundManager().play(soundInstance);
        });
    }

    public void stop(TickableSoundInstanceJS soundInstance) {
        soundInstance.setInstanceInUse(false);
        soundInstance.setLoopable(false); // Prevent looping sound from repeating again
        Minecraft.getInstance().submit(() -> {
            Minecraft.getInstance().getSoundManager().stop(soundInstance);
        });
    }

    public synchronized void queue(SoundCall soundCall) {
        soundCall.validate();
        this.soundCalls.add(soundCall);
    }

    public void invoke(Level world, ScriptVector3f basePos) {
        List<SoundCall> ready;
        synchronized (this) {
            if (soundCalls.isEmpty()) return;
            ready = List.copyOf(soundCalls);
            soundCalls.clear();
        }
        for (SoundCall call : ready) call.run(world, basePos);
    }

    public synchronized ScriptSoundManager copy() {
        return new ScriptSoundManager(new ArrayList<>(this.soundCalls));
    }

    public void addCallsFrom(ScriptSoundManager other) {
        var batch = other.copy().soundCalls;
        if (batch.isEmpty()) return;
        synchronized (this) {
            // A culled car may continue scripting for many frames. Drop stale audio first.
            int limit = 256;
            if (batch.size() >= limit) {
                soundCalls.clear();
                soundCalls.addAll(batch.subList(batch.size() - limit, batch.size()));
            } else {
                int stale = soundCalls.size() + batch.size() - limit;
                if (stale > 0) soundCalls.subList(0, stale).clear();
                soundCalls.addAll(batch);
            }
        }
    }

    public synchronized void reset() {
        this.soundCalls.clear();
    }
}
