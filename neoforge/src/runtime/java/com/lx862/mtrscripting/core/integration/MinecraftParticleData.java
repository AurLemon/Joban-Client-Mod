package com.lx862.mtrscripting.core.integration;

import com.lx862.mtrscripting.core.annotation.ApiInternal;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.resources.ResourceLocation;

@ApiInternal
public class MinecraftParticleData {
    private MinecraftParticleData() {
    }

    public static ParticleOptions getData(ResourceLocation particleId) {
        ParticleType<?> particleType = BuiltInRegistries.PARTICLE_TYPE.get(particleId);
        return particleType instanceof ParticleOptions particleOptions ? particleOptions : null;
    }

    public static void init() {
    }
}
