package com.lx862.mtrscripting.core.util.sound;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import com.lx862.mtrscripting.core.util.ScriptVector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.client.resources.sounds.TickableSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;

public class TickableSoundInstanceJS extends AbstractSoundInstance implements TickableSoundInstance {
    private boolean instanceInUse = false;
    private boolean stopped = false;

    protected TickableSoundInstanceJS(ResourceLocation soundId, String category) {
        this(SoundEvent.createVariableRangeEvent(soundId), SoundSource.valueOf(category));
    }

    protected TickableSoundInstanceJS(SoundEvent sound, SoundSource category) {
        super(sound, category, SoundInstance.createUnseededRandom());
        this.attenuation = SoundInstance.Attenuation.NONE;
    }

    public static TickableSoundInstanceJS create(ResourceLocation soundId, String category) {
        return new TickableSoundInstanceJS(soundId, category);
    }

    public TickableSoundInstanceJS setSoundVolume(float f) {
        this.volume = f;
        return this;
    }

    public TickableSoundInstanceJS setSoundPitch(float f) {
        this.pitch = f;
        return this;
    }

    public TickableSoundInstanceJS setLoopable(boolean canLoop) {
        this.looping = canLoop;
        if (!canLoop) {
            this.stopped = true;
        }
        return this;
    }

    public TickableSoundInstanceJS setLoopDelay(int tick) {
        this.delay = tick;
        return this;
    }

    public TickableSoundInstanceJS setRelative(boolean isRelative) {
        this.relative = isRelative;
        return this;
    }

    public TickableSoundInstanceJS setPos(ScriptVector3f pos) {
        this.x = pos.x();
        this.y = pos.y();
        this.z = pos.z();
        return this;
    }

    public boolean isPlaying() {
        return Minecraft.getInstance().getSoundManager().isActive(this);
    }

    @ApiInternal
    public void setInstanceInUse(boolean isPlaying) {
        this.instanceInUse = isPlaying;
        if (!isPlaying) {
            this.stopped = true;
        }
    }

    @ApiInternal
    public boolean isInstanceInUse() {
        return this.instanceInUse;
    }

    @Override
    public boolean isStopped() {
        return stopped;
    }

    @Override
    public void tick() {
    }
}
