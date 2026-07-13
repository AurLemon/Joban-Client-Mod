package com.lx862.mtrscripting.core.util.sound;

import com.lx862.mtrscripting.core.util.ScriptVector3f;
import net.minecraft.client.Minecraft;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;

public class NonPositionedSoundCall extends SoundCall {
    public NonPositionedSoundCall(ResourceLocation id, float volume, float pitch) {
        super(SoundEvent.createVariableRangeEvent(id), volume, pitch);
    }

    @Override
    public void run(Level world, ScriptVector3f basePos) {
        Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(soundEvent, volume, pitch));
    }
}
