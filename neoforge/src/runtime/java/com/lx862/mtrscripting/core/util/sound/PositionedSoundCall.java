package com.lx862.mtrscripting.core.util.sound;

import com.lx862.mtrscripting.core.util.ScriptVector3f;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.Level;

public class PositionedSoundCall extends SoundCall {
    protected final double x;
    protected final double y;
    protected final double z;

    public PositionedSoundCall(ResourceLocation id, double x, double y, double z, float volume, float pitch) {
        this(id, x, y, z, volume, pitch, "MASTER");
    }

    public PositionedSoundCall(ResourceLocation id, double x, double y, double z, float volume, float pitch, String category) {
        super(SoundEvent.createVariableRangeEvent(id), volume, pitch, category);
        this.x = x;
        this.y = y;
        this.z = z;
    }

    @Override
    public void run(Level world, ScriptVector3f basePos) {
        ScriptVector3f finalPos = basePos.copy();
        finalPos.add((float)x, (float)y, (float)z);
        world.playLocalSound(finalPos.x(), finalPos.y(), finalPos.z(), soundEvent, soundCategory, volume, pitch, false);
    }
}
