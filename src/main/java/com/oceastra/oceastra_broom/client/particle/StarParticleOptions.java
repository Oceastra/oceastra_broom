package com.oceastra.oceastra_broom.client.particle;

// ColoredParticleOptions.java
import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.oceastra.oceastra_broom.ModParticles;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record StarParticleOptions(float dRot, float scale) implements ParticleOptions {

    // 用于序列化的 Codec
    public static final MapCodec<StarParticleOptions> CODEC = RecordCodecBuilder.mapCodec(instance ->
            instance.group(
                    Codec.FLOAT.fieldOf("drot").forGetter(StarParticleOptions::dRot),
                    Codec.FLOAT.fieldOf("scale").forGetter(StarParticleOptions::scale)
            ).apply(instance, StarParticleOptions::new)
    );

    // 用于网络同步的 StreamCodec
    public static final StreamCodec<RegistryFriendlyByteBuf, StarParticleOptions> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, StarParticleOptions::dRot,
            ByteBufCodecs.FLOAT, StarParticleOptions::scale,
            StarParticleOptions::new
    );

    @Override
    public ParticleType<?> getType() {
        return ModParticles.STAR_PARTICLE.get();
    }
}
