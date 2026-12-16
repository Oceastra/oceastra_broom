package com.oceastra.oceastra_broom.client.sound;

import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class EjectingSoundInstance extends AbstractSoundInstance {
    public EjectingSoundInstance(@NotNull LocalPlayer player) {
        super(SoundEvents.FIREWORK_ROCKET_LAUNCH, SoundSource.PLAYERS, RandomSource.create());
        this.looping = false;
        this.delay = 0;
        this.volume = 0.6f;
        this.pitch = 1.0f;  // 音高
        this.x = player.getX();
        this.y = player.getY();
        this.z = player.getZ();
    }
}
