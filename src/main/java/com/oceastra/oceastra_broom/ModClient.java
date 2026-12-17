package com.oceastra.oceastra_broom;

import com.oceastra.oceastra_broom.client.NitrogenBarOverlay;
import com.oceastra.oceastra_broom.client.particle.StarParticleProvider;
import com.oceastra.oceastra_broom.client.render.BroomEntityModel;
import com.oceastra.oceastra_broom.client.render.BroomEntityRenderer;
import com.oceastra.oceastra_broom.client.render.BroomItemRenderer;
import com.oceastra.oceastra_broom.client.render.LanternPendantModel;
import com.oceastra.oceastra_broom.client.render.MarisaPendantModel;
import com.oceastra.oceastra_broom.compat.lambdynlights.LambDynLightsCompat;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import com.oceastra.oceastra_broom.gui.BroomScreen;
import com.oceastra.oceastra_broom.util.TrailManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.world.level.LevelAccessor;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.*;
import net.neoforged.neoforge.client.extensions.common.IClientItemExtensions;
import net.neoforged.neoforge.client.extensions.common.RegisterClientExtensionsEvent;
import net.neoforged.neoforge.client.gui.ConfigurationScreen;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
import net.neoforged.neoforge.event.entity.EntityLeaveLevelEvent;
import net.neoforged.neoforge.event.level.LevelEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

import java.io.IOException;

@Mod(value = ModMain.MODID, dist = Dist.CLIENT)
@EventBusSubscriber(modid = ModMain.MODID, value = Dist.CLIENT)
public class ModClient {
    public ModClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // 条件兼容：LambDynamicLights 动态光源
        event.enqueueWork(LambDynLightsCompat::init);
    }

    // 注册 模型的LayerDef
    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event) {
        event.registerLayerDefinition(BroomEntityModel.LAYER_LOCATION, BroomEntityModel::createBodyLayer);
        event.registerLayerDefinition(MarisaPendantModel.LAYER_LOCATION, MarisaPendantModel::createBodyLayer);
        event.registerLayerDefinition(LanternPendantModel.LAYER_LOCATION, LanternPendantModel::createBodyLayer);
    }

    // 注册物品自定义渲染器
    @SubscribeEvent
    public static void onRegisterClientExtensions(RegisterClientExtensionsEvent event) {
        event.registerItem(new IClientItemExtensions() {
            private BlockEntityWithoutLevelRenderer renderer;

            @Override
            public BlockEntityWithoutLevelRenderer getCustomRenderer() {
                if (renderer == null) {
                    renderer = new BroomItemRenderer();
                }
                return renderer;
            }
        }, ModItems.BROOM_ITEM.get());
    }

    // 注册实体渲染器
    @SubscribeEvent
    public static void onRegisterEntityRenderers(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(ModEntities.BROOM_ENTITY.get(), BroomEntityRenderer::new);
    }

    @SubscribeEvent
    public static void onRenderHUD(RenderGuiEvent.Post event) {
        // 将事件中的 GuiGraphics 和 DeltaTracker 传递给渲染方法
        NitrogenBarOverlay.render(event.getGuiGraphics(), event.getPartialTick());
    }

    // 注册粒子效果和Provider
    @SubscribeEvent
    public static void registerParticleProviders(RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(ModParticles.STAR_PARTICLE.get(), StarParticleProvider::new);
    }

    // 注册着色器
    @SubscribeEvent
    public static void onRegisterShaders(RegisterShadersEvent event) throws IOException {
        ModShaders.registerShaders(event);
    }

    // 注册gui
    @SubscribeEvent
    public static void onRegisterScreens(RegisterMenuScreensEvent event) {
        event.register(ModMenus.BROOM_MENU.get(), BroomScreen::new);
    }

    // 单人游戏里也会收到集成服务端的事件，不能用服务端或旧世界的实体 ID 清理当前拖尾。
    private static boolean isCurrentClientLevel(LevelAccessor level) {
        return level instanceof ClientLevel && level == Minecraft.getInstance().level;
    }

    // 清理拖尾
    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof BroomEntity broom && isCurrentClientLevel(event.getLevel())) {
            TrailManager.removeTrail(broom.getId());
        }
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        var level = event.getLevel();
        // 每 20 物理帧把多余的轨迹清理掉，避免同一个 tick 内每次渲染都重复检查。
        if (isCurrentClientLevel(level) && level.tickRateManager().runsNormally() && level.getGameTime() % 20 == 0) {
            TrailManager.removeMissingBrooms(level);
        }
    }

    @SubscribeEvent
    public static void onLevelUnload(LevelEvent.Unload event) {
        if (isCurrentClientLevel(event.getLevel())) {
            TrailManager.removeAll();
        }
    }
}
