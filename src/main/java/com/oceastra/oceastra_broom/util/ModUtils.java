package com.oceastra.oceastra_broom.util;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

public class ModUtils {
    /** 玩家是否处于可进行扫帚操作的"空闲"状态 */
    public static boolean isPlayerIdle(ServerPlayer player) {
        // 死亡、睡觉、旁观者不响应
        if (player.isDeadOrDying() || player.isSleeping() || player.isSpectator()) return false;
        // 有界面（箱子、工作台等）打开时不响应
        if (player.containerMenu != player.inventoryMenu) return false;
        return true;
    }

    /** 三次Hermite插值. */
    public static Vec3 Hermite(Vec3 start, Vec3 end, Vec3 startTangent, Vec3 endTangent, double t) {
        double s = 1 - t;
        double t2 = t * t;
        double s2 = s * s;

        double h00 = (1 + 2 * t) * s2;
        double h01 = (1 + 2 * s) * t2;
        double h10 = t * s2;
        double h11 = -t2 * s;

        return new Vec3(
                start.x * h00 + end.x * h01 + startTangent.x * h10 + endTangent.x * h11,
                start.y * h00 + end.y * h01 + startTangent.y * h10 + endTangent.y * h11,
                start.z * h00 + end.z * h01 + startTangent.z * h10 + endTangent.z * h11);
    }

    /** Catmull_Rom插值 */
    public static Vec3 Catmull_Rom(Vec3 a, Vec3 b, Vec3 c, Vec3 d, double t) {
        Vec3 startTangent = c.subtract(a).scale(0.5);
        Vec3 endTangent = d.subtract(b).scale(0.5);

        return Hermite(b, c, startTangent, endTangent, t);
    }
}
