package com.oceastra.oceastra_broom.client.particle;

// ColoredParticleType.java
import com.mojang.serialization.MapCodec;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;

public class StarParticleType extends ParticleType<StarParticleOptions> {

    public StarParticleType(boolean overrideLimiter) {
        super(overrideLimiter);
    }

    @Override
    public MapCodec<StarParticleOptions> codec() {
        return StarParticleOptions.CODEC;
    }

    @Override
    public StreamCodec<? super RegistryFriendlyByteBuf, StarParticleOptions> streamCodec() {
        return StarParticleOptions.STREAM_CODEC;
    }
}