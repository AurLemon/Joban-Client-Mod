package com.lx862.mtrscripting.core.util.sound;

import com.lx862.mtrscripting.core.util.ScriptVector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;

public class NonPositionedSoundCall extends SoundCall {
    public NonPositionedSoundCall(ResourceLocation id, float volume, float pitch) {
        this(id, volume, pitch, "MASTER");
    }

    public NonPositionedSoundCall(ResourceLocation id, float volume, float pitch, String category) {
        super(SoundEvent.createVariableRangeEvent(id), volume, pitch, category);
    }

    @Override
    public void run(Level world, ScriptVector3f basePos) {
        Minecraft.getInstance().getSoundManager().play(new SimpleSoundInstance(soundEvent.getLocation(),
                soundCategory, volume, pitch, net.minecraft.client.resources.sounds.SoundInstance.createUnseededRandom(),
                false, 0, net.minecraft.client.resources.sounds.SoundInstance.Attenuation.NONE, 0, 0, 0, true));
    }
}
