package com.oceastra.oceastra_broom.client;

import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.util.Mth;

public class NitrogenBarOverlay {
    private static final int WIDTH = 80;
    private static final int GOLD = 0xFFFFCA42;
    private static final int LIGHT = 0xFFFFF7C0;
    private static final int DARK = 0xFF291827;
    private static final int[] FILL = {0xFFFFF1A0, GOLD, GOLD, 0xFFFFAB27, 0xFFDE741C};

    public static void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
        var player = Minecraft.getInstance().player;
        if (player == null || !(player.getVehicle() instanceof BroomEntity broom)) return;
        if (broom.nitrogen < BroomEntity.MAX_NITROGEN * 0.2) return;

        float partialTick = deltaTracker.getGameTimeDeltaPartialTick(false);
        double charge = Mth.lerp(partialTick, broom.nitrogenO, broom.nitrogen);
        int filled = Mth.clamp((int) Math.round(WIDTH * charge / BroomEntity.MAX_NITROGEN), 0, WIDTH);
        boolean full = broom.nitrogen >= BroomEntity.MAX_NITROGEN;
        double time = broom.tickCount + (double) partialTick;
        int x = 14;
        int y = graphics.guiHeight() - 44;

        // 同一批次绘制所有像素，避免每个星屑和电弧像素都单独提交。
        graphics.drawManaged(() -> {
            drawBar(graphics, x, y, filled, time, full);
            drawSparks(graphics, x, y, filled, time, full);
            if (full) {
                drawArc(graphics, x, y, -1, broom.tickCount / 2);
                drawArc(graphics, x, y, 1, broom.tickCount / 2);
            }
            drawStar(graphics, x - 2, y, broom.canUseNitrogen());
            drawStar(graphics, x + filled, y, true);
            double burst = (time - broom.lastFullNitrogenTick) / 8.0;
            if (burst >= 0 && burst < 1) {
                drawBurst(graphics, x + WIDTH, y, burst);
            }
        });
    }

    private static void drawBar(GuiGraphics g, int x, int y, int filled, double time, boolean full) {
        g.fill(x - 2, y - 5, x + WIDTH + 2, y + 6, DARK);
        g.fill(x - 3, y - 3, x + WIDTH + 3, y + 4, DARK);
        g.fill(x - 1, y - 4, x + WIDTH + 1, y + 5, 0xFF995021);
        g.fill(x - 1, y - 4, x + WIDTH + 1, y - 3, full ? LIGHT : 0xFFE8B450);
        g.fill(x, y - 3, x + WIDTH, y + 4, 0xFF392437);

        int shine = (int) (time * 1.5 % (WIDTH + 20)) - 8;
        for (int row = 0; row < FILL.length; row++) {
            int top = y - 2 + row;
            g.fill(x, top, x + filled, top + 1, FILL[row]);
            int column = shine - row;
            if (column >= 0 && column + 2 <= filled) {
                g.fill(x + column, top, x + column + 2, top + 1, 0xFFFFFFCA);
            }
        }
        for (int mark = x + WIDTH / 4; mark < x + WIDTH; mark += WIDTH / 4) {
            g.fill(mark, y - 3, mark + 1, y + 4, DARK);
            g.fill(mark, y - 4, mark + 1, y - 2, LIGHT);
        }
        // 左侧三道彗尾。
        for (int i = 0; i < 3; i++) {
            int left = x - 12 + 3 * i;
            int top = y - 3 + 3 * i;
            g.fill(left, top, x - 2 + i, top + 1, GOLD);
            g.fill(left + 2, top + 1, x - 2 + i, top + 2, 0xFF995021);
        }
    }

    private static void drawStar(GuiGraphics g, int x, int y, boolean lit) {
        int color = lit ? GOLD : 0xFFA57848;
        for (int row = -5; row <= 5; row++) {
            int distance = Math.abs(row);
            int radius = switch (distance) {
                case 0 -> 5;
                case 1 -> 2;
                case 2 -> 1;
                default -> 0;
            };
            g.fill(x - radius - 1, y + row, x + radius + 2, y + row + 1, DARK);
            g.fill(x - radius, y + row, x + radius + 1, y + row + 1, color);
        }
        if (lit) {
            g.fill(x - 3, y, x + 4, y + 1, LIGHT);
            g.fill(x, y - 3, x + 1, y + 4, LIGHT);
            g.fill(x - 1, y - 1, x + 2, y + 2, 0xFFFFFFFF);
        }
    }

    private static void drawSparks(GuiGraphics g, int x, int y, int filled, double time, boolean full) {
        int count = full ? 14 : 5;
        for (int i = 0; i < count; i++) {
            double phase = (time * 0.036 + i * 0.413) % 1;
            int px = x + (int) (((i * 0.619 + time * 0.003) % 1) * filled);
            int py = y + (i % 2 == 0 ? -1 : 1) * (6 + (int) (phase * 9));
            int alpha = (int) (255 * Math.sin(phase * Math.PI)) << 24;
            if (i % 3 == 0 && phase > 0.28 && phase < 0.68) {
                g.fill(px - 1, py, px + 2, py + 1, alpha | 0xFFCA42);
                g.fill(px, py - 1, px + 1, py + 2, alpha | 0xFFCA42);
            }
            g.fill(px, py, px + 1, py + 1, alpha | 0xFFF7C0);
        }
    }

    private static void drawBurst(GuiGraphics g, int x, int y, double progress) {
        int color = ((int) (255 * (1 - progress)) << 24) | 0xFFF7C0;
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6;
            int px = x + (int) Math.round(Math.cos(angle) * (3 + 16 * progress));
            int py = y + (int) Math.round(Math.sin(angle) * (3 + 12 * progress));
            g.fill(px, py, px + 2, py + 1, color);
        }
    }

    private static void drawArc(GuiGraphics g, int x, int y, int side, int frame) {
        // 两端落在边框上，逐列连接相邻高度，使电弧在像素网格上连续。
        for (int half = 0; half < 2; half++) {
            int start = x + half * WIDTH / 2 + 2 + Math.floorMod(frame * 2 + side * 7 + half * 11, 15);
            int previous = y + side * 5;
            for (int i = 0; i < 20; i++) {
                double envelope = Math.sin(Math.PI * i / 19);
                int height = (int) Math.round(envelope * (2 + 1.6 * Math.sin(i * 0.8 + frame * 2 + half + side)));
                int py = y + side * (5 + height);
                int px = start + i;
                g.fill(px, Math.min(previous, py), px + 1, Math.max(previous, py) + 1, GOLD);
                g.fill(px, py, px + 1, py + 1, 0xFFFFFDE3);
                previous = py;
            }
        }
    }
}
