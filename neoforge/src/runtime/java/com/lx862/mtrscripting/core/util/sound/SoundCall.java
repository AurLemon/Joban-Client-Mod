package com.lx862.mtrscripting.core.util.sound;

import com.lx862.mtrscripting.core.api.ScriptResultCall;
import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.util.ScriptVector3f;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;

public abstract class SoundCall implements ScriptResultCall {
    protected final SoundEvent soundEvent;
    protected final net.minecraft.sounds.SoundSource soundCategory;
    protected final float volume;
    protected final float pitch;

    public SoundCall(SoundEvent soundEvent, float volume, float pitch) {
        this(soundEvent, volume, pitch, "MASTER");
    }

    protected SoundCall(SoundEvent soundEvent, float volume, float pitch, String category) {
        soundCategory = net.minecraft.sounds.SoundSource.valueOf(category.toUpperCase(java.util.Locale.ROOT));
        this.soundEvent = soundEvent;
        this.volume = volume;
        this.pitch = pitch;
    }

    @ApiInternal
    public abstract void run(Level world, ScriptVector3f basePos);

    @Override
    public void validate() {
        if(this.soundEvent == null) throw new IllegalStateException("SoundEvent must not be null!");
        if(!Float.isFinite(volume) || volume < 0) throw new IllegalStateException("Volume must not be negative!");
        if(!Float.isFinite(pitch) || pitch < 0) throw new IllegalStateException("Pitch must not be negative!");
    }
}
