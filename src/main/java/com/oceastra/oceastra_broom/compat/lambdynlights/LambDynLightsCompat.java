package com.oceastra.oceastra_broom.compat.lambdynlights;

import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import dev.lambdaurora.lambdynlights.api.entity.luminance.EntityLuminance;
import dev.lambdaurora.lambdynlights.api.item.ItemLightSourceManager;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.neoforged.fml.ModList;

/**
 * LambDynamicLights 条件兼容层。
 *
 * <p>将实际引用 API 的代码隔离在内部类 {@link LazyHolder} 中，确保 ClassLoader
 * 只在确认模组已加载后才加载该类，避免 {@link NoClassDefFoundError}。</p>
 */
public final class LambDynLightsCompat {
    private static final String MOD_ID = "lambdynlights";
    private static boolean initialized = false;

    private LambDynLightsCompat() {
    }

    /**
     * 在客户端初始化阶段调用。安全可重复。
     */
    public static void init() {
        if (initialized) return;
        // 检测是否加载了动态光源lambdynlights
        if (!ModList.get().isLoaded(MOD_ID)) {
            ModMain.LOGGER.debug("[LambDynLights] Mod not found, skipping.");
            return;
        }

        try {
            LazyHolder.register();
            initialized = true;
            ModMain.LOGGER.info("[LambDynLights] Registered — lantern pendant emits light level 15.");
        } catch (Exception e) {
            ModMain.LOGGER.warn("[LambDynLights] Failed to register: {}", e.getMessage());
        }
    }

    // ──────────────────────────────────────────────
    //  内部类：仅在确认 mod 加载后才被加载，
    //  此时 API 类必定在 classpath 上。
    // ──────────────────────────────────────────────
    private static final class LazyHolder {
        static void register() {
            // 注册亮度类型 + 记录返回的 Type 供 type() 方法返回
            var id = ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "lantern_pendant_light");
            var lum = new BroomLanternLuminance();
            BroomLanternLuminance.MY_TYPE = EntityLuminance.Type.registerSimple(id, lum);
        }
    }

    private static class BroomLanternLuminance implements EntityLuminance {
        static EntityLuminance.Type MY_TYPE;

        @Override
        public int getLuminance(ItemLightSourceManager manager, Entity entity) {
            if (entity instanceof BroomEntity broom) {
                ItemStack pendant = broom.getContainerItem(0);
                if (pendant.is(Items.LANTERN)) {
                    return 15;
                } else if (pendant.is(Items.SOUL_LANTERN)) {
                    return 10;
                }
            }
            return 0;
        }

        @Override
        public EntityLuminance.Type type() {
            return MY_TYPE;
        }
    }
}
