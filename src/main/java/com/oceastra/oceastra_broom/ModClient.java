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
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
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

import java.io.IOException;

// This class will not load on dedicated servers. Accessing client side code from here is safe.
@Mod(value = ModMain.MODID, dist = Dist.CLIENT)
// You can use EventBusSubscriber to automatically register all static methods in the class annotated with @SubscribeEvent
@EventBusSubscriber(modid = ModMain.MODID, value = Dist.CLIENT)
public class ModClient {
    public ModClient(ModContainer container) {
        // Allows NeoForge to create a config screen for this mod's configs.
        // The config screen is accessed by going to the Mods screen > clicking on your mod > clicking on config.
        // Do not forget to add translations for your config options to the en_us.json file.
        container.registerExtensionPoint(IConfigScreenFactory.class, ConfigurationScreen::new);
    }

    @SubscribeEvent
    static void onClientSetup(FMLClientSetupEvent event) {
        // Some client setup code
        ModMain.LOGGER.info("HELLO FROM CLIENT SETUP");
        ModMain.LOGGER.info("MINECRAFT NAME >> {}", Minecraft.getInstance().getUser().getName());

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

    // 清理拖尾
    @SubscribeEvent
    public static void onEntityLeave(EntityLeaveLevelEvent event) {
        if (event.getEntity() instanceof BroomEntity) {
            TrailManager.removeTrail(event.getEntity().getId());
        }
    }
}
