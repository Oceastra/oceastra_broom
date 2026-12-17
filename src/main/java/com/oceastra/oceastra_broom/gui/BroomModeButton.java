package com.oceastra.oceastra_broom.gui;

import com.oceastra.oceastra_broom.ModMain;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

import java.util.Map;
import java.util.function.Consumer;
import java.util.function.Function;

// AI生成的自定义纹理按钮类
//        ———— Agent: Claude Code
//        ———— LLM: DeepSeek V4 flash

/**
 * 自定义模式切换按钮 —— 泛型化，专为扫帚面板的三个模式按钮设计。
 * <p>三个按钮共用 {@code textures/gui/button/} 下的普通、悬浮和聚焦背景。
 * 各模式的图标由 {@link BroomScreen} 指定。
 */
public class BroomModeButton<T extends Enum<T>> extends AbstractWidget {

    // ================ 三个状态共用的背景纹理 ================
    private static final ResourceLocation BG_NORMAL   = rl("textures/gui/button/broom_mode_button.png");
    private static final ResourceLocation BG_HOVERED  = rl("textures/gui/button/broom_mode_button_hovered.png");
    private static final ResourceLocation BG_FOCUSED = rl("textures/gui/button/broom_mode_button_focused.png");

    // ==================== 实例字段 ====================
    private final T[] values;
    private T currentValue;
    private final Map<T, ResourceLocation> iconMap;
    private final Function<T, Component> textProvider;
    private final Function<T, Component> tooltipProvider;
    private final Consumer<T> onValueChange;

    /**
     * @param x                按钮左上角的屏幕 X 坐标
     * @param y                按钮左上角的屏幕 Y 坐标
     * @param width            按钮宽度
     * @param height           按钮高度
     * @param values           枚举值数组（以供循环）
     * @param currentValue     当前选中的枚举值
     * @param iconMap          各枚举值 → 图标纹理（按按钮尺寸绘制）
     * @param textProvider     预留显示文本，当前按钮只绘制图标
     * @param tooltipProvider  各枚举值 → 工具提示文本（可用 \n 换行）
     * @param onValueChange    点击循环后的回调
     */
    public BroomModeButton(int x, int y, int width, int height,
                           T[] values, T currentValue,
                           Map<T, ResourceLocation> iconMap,
                           Function<T, Component> textProvider,
                           Function<T, Component> tooltipProvider,
                           Consumer<T> onValueChange) {
        super(x, y, width, height, Component.empty());
        this.values = values;
        this.currentValue = currentValue;
        this.iconMap = iconMap;
        this.textProvider = textProvider;
        this.tooltipProvider = tooltipProvider;
        this.onValueChange = onValueChange;
        if (tooltipProvider != null) {
            this.setTooltip(Tooltip.create(tooltipProvider.apply(currentValue)));
        }
    }

    /** 当前选中的枚举值 */
    public T getCurrentValue() {
        return currentValue;
    }

    /** 点击 → 循环到下一个枚举值 */
    @Override
    public void onClick(double mouseX, double mouseY) {
        currentValue = values[(currentValue.ordinal() + 1) % values.length];
        onValueChange.accept(currentValue);
        // 切换后刷新 tooltip
        if (tooltipProvider != null) {
            this.setTooltip(Tooltip.create(tooltipProvider.apply(currentValue)));
        }
    }

    @Override
    protected void renderWidget(@NotNull GuiGraphics guiGraphics,
                                int mouseX, int mouseY, float partialTick) {

        // ======== 1. 背景纹理 ========
        ResourceLocation bgTex;
        if (this.isHovered()) {
            bgTex = BG_HOVERED;
        } else if(this.isFocused()) {
            bgTex = BG_FOCUSED;
        } else {
            bgTex = BG_NORMAL;
        }
        // 假设纹理原始像素 == 按钮尺寸；若不匹配可将最后两个参数改为实际纹理尺寸
        guiGraphics.blit(bgTex, getX(), getY(), 0, 0, width, height, width, height);

        // ======== 2. 图标 ========
        ResourceLocation icon = iconMap.get(currentValue);
        if (icon != null) {
            guiGraphics.blit(icon, getX(), getY(), 0, 0, width, height, width, height);
        }
    }

    @Override
    protected void updateWidgetNarration(@NotNull NarrationElementOutput output) {
        this.defaultButtonNarrationText(output);
    }

    // ================ 工具方法 ================

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(ModMain.MODID, path);
    }
}
