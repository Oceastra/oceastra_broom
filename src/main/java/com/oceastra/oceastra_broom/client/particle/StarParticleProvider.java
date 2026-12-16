package com.oceastra.oceastra_broom.client.particle;

// ColoredParticleProvider.java
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.client.particle.ParticleProvider;
import net.minecraft.client.particle.SpriteSet;

public class StarParticleProvider implements ParticleProvider<StarParticleOptions> {

    private final SpriteSet sprites;

    public StarParticleProvider(SpriteSet sprites) {
        this.sprites = sprites;
    }

    @Override
    public Particle createParticle(StarParticleOptions options, ClientLevel level,
                                   double x, double y, double z,
                                   double xSpeed, double ySpeed, double zSpeed) {
        return new StarParticle(level, x, y, z, xSpeed, ySpeed, zSpeed, options, sprites);
    }
}