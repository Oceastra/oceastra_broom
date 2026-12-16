package com.oceastra.oceastra_broom.client.sound;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public class ModSoundsManager {
    private static FlyingSoundInstance currentFlyingSound;
    private static EjectingSoundInstance currentEjectingSound;

    public static void startFlyingSound(LocalPlayer player) {
        // 先停止旧的，防止多次触发导致声音叠加
        stopFlyingSound();
        currentFlyingSound = new FlyingSoundInstance(player);
        Minecraft.getInstance().getSoundManager().play(currentFlyingSound);
    }

    public static void stopFlyingSound() {
        if (currentFlyingSound != null) {
            //currentFlyingSound.stop(); // 假设你有 stop 方法，或者通过其他方式终止
            currentFlyingSound = null;
        }
    }

    // 氮气加速同理
    public static void startEjectingSound(LocalPlayer player) {
        stopEjectingSound();
        currentEjectingSound = new EjectingSoundInstance(player);
        Minecraft.getInstance().getSoundManager().play(currentEjectingSound);
    }

    public static void stopEjectingSound() {
        if (currentEjectingSound != null) {
            //currentEjectingSound.stop();
            currentEjectingSound = null;
        }
    }

    // 在维度切换、退出世界时可能需要清理
    public static void cleanup() {
        stopFlyingSound();
        stopEjectingSound();
    }
}
