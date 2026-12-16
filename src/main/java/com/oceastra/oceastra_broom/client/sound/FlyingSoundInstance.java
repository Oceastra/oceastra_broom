package com.oceastra.oceastra_broom.client.sound;


import com.oceastra.oceastra_broom.ClientConfigHolder;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class FlyingSoundInstance extends AbstractTickableSoundInstance {
    private final LocalPlayer player;

    public FlyingSoundInstance(@NotNull LocalPlayer player) {
        super(SoundEvents.ELYTRA_FLYING, SoundSource.PLAYERS, RandomSource.create());
        this.player = player;
        this.looping = true;
        this.delay = 0;     // 启动播放的延迟
        this.volume = 0.5f;
        this.pitch = 1.0f;  // 音高
        this.x = player.getX();
        this.y = player.getY();
        this.z = player.getZ();
    }

    @Override
    public void tick() {
        if(player == null || !player.isAlive() || !(player.getVehicle() instanceof BroomEntity broom)) {
            this.stop();
            return;
        }
        this.updateVolume(broom);
        this.x = player.getX();
        this.y = player.getY();
        this.z = player.getZ();
    }

    protected static final double minSoundSpeed = 0.7d;

    protected void updateVolume(BroomEntity broom) {
        double speedX = broom.getDeltaMovement().x();
        double speedZ = broom.getDeltaMovement().z();

        double speedHorizontal = Math.sqrt(speedX * speedX + speedZ * speedZ);
        this.volume = (float) (1.0f * (speedHorizontal - minSoundSpeed) / (ClientConfigHolder.getMaxHorizontalSpeed() - minSoundSpeed));
    }

    @Override
    public boolean canPlaySound() {
        return Minecraft.getInstance().player != null && player != null &&
                Minecraft.getInstance().player.getId() == player.getId();
    }

}
