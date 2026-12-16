package com.oceastra.oceastra_broom.client;

import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.DeltaTracker;
import net.minecraft.util.Mth;

public class NitrogenBarOverlay {

    // 进度条的长、宽和位置
    private static final int BAR_WIDTH = 80;
    private static final int BAR_HEIGHT = 8;
    private static final int BAR_X_OFFSET = 10;   // 距屏幕左边的距离
    private static final int BAR_Y_OFFSET = 40;   // 距屏幕底部的距离

    private static final float PERCENTAGE_TO_SHOW = 0.2f;

    // 核心渲染方法，稍后会在事件中调用
    public static void render(GuiGraphics guiGraphics, DeltaTracker deltaTracker) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // 检查玩家是否骑乘着 BroomEntity 实例
        if (!(mc.player.getVehicle() instanceof BroomEntity broom)) return;

        // 只有氮气条超过一定值才显示氮气条
        if(broom.nitrogen / BroomEntity.maxNitrogen < PERCENTAGE_TO_SHOW) return;

        // 获取当前氮气值和最大值
        double nitrogen = Mth.lerp(deltaTracker.getGameTimeDeltaPartialTick(false), broom.nitrogenO, broom.nitrogen);

        float fillPercent = (float) Math.min(nitrogen / BroomEntity.maxNitrogen, 1.0);

        // 计算屏幕位置
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();
        int x = BAR_X_OFFSET;
        int y = screenHeight - BAR_Y_OFFSET - BAR_HEIGHT;


        // 绘制半透明背景
        guiGraphics.fill(x, y, x + BAR_WIDTH, y + BAR_HEIGHT, 0x80000000);
        // 绘制深青色氮气条
        int filledWidth = (int) (BAR_WIDTH * fillPercent);
        guiGraphics.fill(x, y, x + filledWidth, y + BAR_HEIGHT, 0xFF00BFFF);
        // 绘制边框
        guiGraphics.renderOutline(x, y, BAR_WIDTH, BAR_HEIGHT, 0xFFFFFFFF);
    }
}