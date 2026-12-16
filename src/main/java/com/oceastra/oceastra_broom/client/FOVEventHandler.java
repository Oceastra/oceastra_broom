package com.oceastra.oceastra_broom.client;

import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = ModMain.MODID, value = Dist.CLIENT)
public class FOVEventHandler {
    public static final double SPRINT_FOV_FACTOR = 1.05D;
    public static final double EJECT_FOV_FACTOR = 1.1D;
    private static double modFOV = 1.0D;
    @SubscribeEvent
    public static void onFOVUpdate(ViewportEvent.ComputeFov event) {
        event.setFOV(event.getFOV() * modFOV);

        double partialTick = event.getPartialTick();
        Player player = Minecraft.getInstance().player;
        if(player != null && player.getVehicle() instanceof BroomEntity broom) {
            if(broom.ejectingNitrogen > 0D) {
                modFOV = Mth.lerp(partialTick, modFOV, EJECT_FOV_FACTOR);
            } else if(broom.sprinting) {
                modFOV = Mth.lerp(partialTick, modFOV, SPRINT_FOV_FACTOR);
            } else {
                modFOV = Mth.lerp(partialTick, modFOV, 1.0D);
            }
        } else {
            modFOV = Mth.lerp(partialTick, modFOV, 1.0D);
        }
    }

}
