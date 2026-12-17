package com.oceastra.oceastra_broom.mixin;

import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.server.level.ServerEntity;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerEntity.class)
public abstract class ServerEntityMixin {
    @Shadow @Final private Entity entity;
    @Shadow private boolean wasRiding;

    @Inject(method = "sendChanges", at = @At("HEAD"))
    private void oceastra_broom$syncAbsolutePosition(CallbackInfo ci) {
        if (this.entity instanceof BroomEntity broom && broom.consumeAbsoluteSyncRequest()) {
            // 1.21.1 先同步乘客列表，再检查移动。复用原版实体脱离载具时的绝对同步分支，
            // 让同一次 sendChanges 发出绝对位置、更新 VecDeltaCodec 并清除两个标记。
            broom.hasImpulse = true;
            this.wasRiding = true;
        }
    }
}
