package com.oceastra.oceastra_broom.gui;

import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import com.oceastra.oceastra_broom.network.packet.C2SChangeModePacket;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;

import java.util.Map;

public class BroomScreen extends AbstractContainerScreen<BroomMenu> {

    // ==================== 构造器 ====================

    public BroomScreen(BroomMenu menu, Inventory playerInventory, Component title) {
        super(menu, playerInventory, title);
        this.imageWidth = 176;
        this.imageHeight = 190;
    }

    // ==================== 按钮实例 ====================

    private BroomModeButton<BroomEntity.HoverMode> hoverModeButton;
    private BroomModeButton<BroomEntity.SitMode> sitModeButton;
    private BroomModeButton<BroomEntity.EffectMode> effectModeButton;

    // ==================== 图标映射 ====================

    private static final Map<BroomEntity.SitMode, ResourceLocation> SIT_ICONS = Map.of(
            BroomEntity.SitMode.LEFT,  rl("textures/gui/button/icon/sit_left.png"),
            BroomEntity.SitMode.FRONT, rl("textures/gui/button/icon/sit_front.png"),
            BroomEntity.SitMode.RIGHT, rl("textures/gui/button/icon/sit_right.png")
    );
    private static final Map<BroomEntity.HoverMode, ResourceLocation> HOVER_ICONS = Map.of(
            BroomEntity.HoverMode.NEVER, rl("textures/gui/button/icon/hover_never.png"),
            BroomEntity.HoverMode.ALWAYS, rl("textures/gui/button/icon/hover_always.png"),
            BroomEntity.HoverMode.SMART, rl("textures/gui/button/icon/hover_smart.png")
    );
    private static final Map<BroomEntity.EffectMode, ResourceLocation> EFFECT_ICONS = Map.of(
            BroomEntity.EffectMode.ALL_OFF,        rl("textures/gui/button/icon/effect_all_off.png"),
            BroomEntity.EffectMode.PARTICLES_ONLY, rl("textures/gui/button/icon/effect_particles.png"),
            BroomEntity.EffectMode.TRAIL_ONLY,     rl("textures/gui/button/icon/effect_trail.png"),
            BroomEntity.EffectMode.ALL_ON,         rl("textures/gui/button/icon/effect_all_on.png")
    );

    // ==================== 初始化 ====================

    @Override
    protected void init() {
        super.init();

        this.hoverModeButton = new BroomModeButton<>(
                this.width / 2 - 55, this.height / 2 - 12, 20, 20,
                BroomEntity.HoverMode.values(), this.menu.currentHoverMode,
                HOVER_ICONS,
                mode -> Component.translatable("gui.oceastra_broom.hovermode." + mode.name()),
                mode -> Component.translatable("gui.oceastra_broom.hovermode." + mode.name() + ".tooltip"),
                newValue -> {
                    this.menu.currentHoverMode = newValue;
                    PacketDistributor.sendToServer(new C2SChangeModePacket(newValue));
                }
        );
        this.addRenderableWidget(this.hoverModeButton);

        this.sitModeButton = new BroomModeButton<>(
                this.width / 2 - 10, this.height / 2 - 12, 20, 20,
                BroomEntity.SitMode.values(), this.menu.currentSitMode,
                SIT_ICONS,
                mode -> Component.translatable("gui.oceastra_broom.sitmode." + mode.name()),
                mode -> Component.translatable("gui.oceastra_broom.sitmode." + mode.name() + ".tooltip"),
                newValue -> {
                    this.menu.currentSitMode = newValue;
                    PacketDistributor.sendToServer(new C2SChangeModePacket(newValue));
                }
        );
        this.addRenderableWidget(this.sitModeButton);

        this.effectModeButton = new BroomModeButton<>(
                this.width / 2 + 35, this.height / 2 - 12, 20, 20,
                BroomEntity.EffectMode.values(), this.menu.currentEffectMode,
                EFFECT_ICONS,
                mode -> Component.translatable("gui.oceastra_broom.effectmode." + mode.name()),
                mode -> Component.translatable("gui.oceastra_broom.effectmode." + mode.name() + ".tooltip"),
                newValue -> {
                    this.menu.currentEffectMode = newValue;
                    PacketDistributor.sendToServer(new C2SChangeModePacket(newValue));
                }
        );
        this.addRenderableWidget(this.effectModeButton);
    }

    // ==================== 纹理 ====================

    private static final ResourceLocation BACKGROUND =
            ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "textures/gui/broom_menu.png");

    // ==================== 渲染 ====================

    @Override
    protected void renderBg(@NotNull GuiGraphics guiGraphics, float partialTick, int mouseX, int mouseY) {
        guiGraphics.blit(
                BACKGROUND,
                this.leftPos, this.topPos,
                this.imageWidth, this.imageHeight,
                0, 0,
                352, 380,
                512, 512
        );
    }

    @Override
    public void render(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTick) {
        this.renderBackground(guiGraphics, mouseX, mouseY, partialTick);
        super.render(guiGraphics, mouseX, mouseY, partialTick);
        this.renderTooltip(guiGraphics, mouseX, mouseY);
    }

    @Override
    protected void renderLabels(GuiGraphics guiGraphics, int mouseX, int mouseY) {
        // 自定义面板，不显示标题和物品栏文字
    }

    // ================ 工具方法 ================

    private static ResourceLocation rl(String path) {
        return ResourceLocation.fromNamespaceAndPath(ModMain.MODID, path);
    }
}
