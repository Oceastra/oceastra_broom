package com.oceastra.oceastra_broom.mixin;

import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.AABB;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Entity.class)
public class EntityMixin {
    // 扫帚有人操控时的碰撞箱的扩展
    // 向上扩展防止玩家卡墙
    private static final double YP_OFFSET = 1.25d;

    // 直接粗暴修改getBoundingBox返回值会导致阻挡玩家操作
    // 因此只改Entity#collide中调用this.getBoundingBox()，替换成扩展后的碰撞箱
    @Redirect(
            method = {"collide"},
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;getBoundingBox()Lnet/minecraft/world/phys/AABB;"
            )
    )
    private AABB oceastra_broom$redirectGetBoundingBox(Entity instance) {
        AABB bb = instance.getBoundingBox();
        if (instance instanceof BroomEntity broom && broom.hasControllingPassenger()) {
            return bb.setMaxY(bb.maxY + YP_OFFSET);
        }
        return bb;
    }

    @Redirect(
            method = "collide",
            at = @At(
                    value = "INVOKE",
                    target = "onGround()Z"
            )
    )
    private boolean oceastra_broom$redirectOnGround(Entity self) {
        // 当实体为BroomEntity时，onGround()始终返回true————在空中也能启用auto-step
        // 不污染onGround语义
        return self instanceof BroomEntity || self.onGround();
    }

}
