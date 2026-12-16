package com.oceastra.oceastra_broom;

// ModParticles.java
import com.oceastra.oceastra_broom.client.particle.StarParticleType;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModParticles {
    public static final DeferredRegister<ParticleType<?>> PARTICLE_TYPES =
            DeferredRegister.create(Registries.PARTICLE_TYPE, ModMain.MODID);

    public static final Supplier<StarParticleType> STAR_PARTICLE =
            PARTICLE_TYPES.register("star_particle", () -> new StarParticleType(false));
}
