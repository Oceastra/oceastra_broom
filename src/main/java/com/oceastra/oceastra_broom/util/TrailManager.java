package com.oceastra.oceastra_broom.util;

import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class TrailManager {
    // 原来 10 个采样点之间相隔 9 个 tick。
    public static final int LIFETIME_TICKS = 9;

    private record Sample(Vec3 position, long sampleTime) {}

    public static class Trail {
        private final List<Sample> points = new ArrayList<>();

        public int size() {
            return points.size();
        }

        private void addPoint(Vec3 position, long sampleTime) {
            if (!points.isEmpty()) {
                long lastTime = sampleTimeAt(size() - 1);
                if (sampleTime < lastTime || sampleTime - lastTime > LIFETIME_TICKS) {
                    points.clear();
                } else if (sampleTime == lastTime) {
                    points.set(size() - 1, new Sample(position, sampleTime));
                    return;
                }
            }
            this.pruneExpired(sampleTime - 1.0);
            points.add(new Sample(position, sampleTime));
        }

        public void pruneExpired(double renderTime) {
            // 尾尖落在 B → C 上时，保留 B 和计算切线所需的前邻点 A。
            double cutoff = renderTime - LIFETIME_TICKS;
            while (size() > 2 && sampleTimeAt(2) <= cutoff) {
                points.removeFirst();
            }
        }

        public long sampleTimeAt(int index) {
            return points.get(index).sampleTime();
        }

        public Vec3 positionAt(double time, double headTime) {
            int segment = 0;
            while (segment < size() - 2 && sampleTimeAt(segment + 1) <= time) {
                segment++;
            }
            long from = sampleTimeAt(segment);
            double t = (time - from) / (sampleTimeAt(segment + 1) - from);
            Vec3 b = at(segment);
            Vec3 c = at(segment + 1);
            if (b.equals(c)) return b;
            // 最新段跟随帚尾做帧间插值，此时还没有后邻点。
            if (segment == size() - 2) return b.lerp(c, t);

            Vec3 a = segment > 0 ? at(segment - 1) : b.add(b.subtract(c));
            Vec3 d = at(segment + 2);
            Vec3 curve = ModUtils.Catmull_Rom(a, b, c, d, t);
            // 新点到来时，上一段从刚画完的直线逐帧过渡到完整样条。
            if (segment == size() - 3) {
                long turnTime = sampleTimeAt(segment + 1);
                double blend = (headTime - turnTime) / (sampleTimeAt(segment + 2) - turnTime);
                return b.lerp(c, t).lerp(curve, Math.clamp(blend, 0.0, 1.0));
            }
            return curve;
        }

        public Vec3 at(int index) {
            return points.get(index).position();
        }
    }

    private static final Map<Integer, Trail> trails = new HashMap<>();

    public static void addPoint(int entityId, Vec3 position, long sampleTime) {
        trails.computeIfAbsent(entityId, id -> new Trail()).addPoint(position, sampleTime);
    }

    public static Map<Integer, Trail> getTrails() {
        return trails;
    }

    public static void removeMissingBrooms(Level level) {
        trails.keySet().removeIf(id -> !(level.getEntity(id) instanceof BroomEntity));
    }

    public static void removeTrail(int entityId) {
        trails.remove(entityId);
    }

    public static void removeAll() {
        trails.clear();
    }
}
