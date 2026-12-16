package com.oceastra.oceastra_broom.mixin;

import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * 骑扫帚时强制坐姿。
 * 在 updatePlayerPose 执行完毕后检查并覆盖，不取消原始调用。
 */
@Mixin(Player.class)
public class PlayerMixin {

    @Inject(
            method = {"updatePlayerPose"},
            at = @At("RETURN")
    )
    private void oceastra_broom$updatePlayerPose(CallbackInfo ci) {
        Entity vehicle = ((Player) (Object) this).getVehicle();
        if (vehicle instanceof BroomEntity) {
            ((Player) (Object) this).setPose(Pose.SITTING);
        }
    }
}
