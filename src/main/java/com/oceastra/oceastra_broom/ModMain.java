package com.oceastra.oceastra_broom;

import com.oceastra.oceastra_broom.datagen.ModBlockStateProvider;
import com.oceastra.oceastra_broom.datagen.ModItemModelProvider;
import com.oceastra.oceastra_broom.datagen.ModRecipeProvider;
import com.oceastra.oceastra_broom.network.PacketRegister;
import com.oceastra.oceastra_broom.network.packet.S2CConfigSyncPacket;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.server.ServerAboutToStartEvent;

import javax.annotation.Nonnull;

import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(ModMain.MODID)
public class ModMain {
    // Define mod id in a common place for everything to reference
    public static final String MODID = "oceastra_broom";
    // Directly reference a slf4j logger
    public static final Logger LOGGER = LogUtils.getLogger();
    // 本MOD的构造函数，当模组被加载时执行的第一行代码就从这里开始
    public ModMain(@Nonnull IEventBus modEventBus, ModContainer modContainer) {
        ModItems.CREATIVE_MODE_TABS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        ModEntities.ENTITIES.register(modEventBus);
        // 注册自定义粒子效果
        ModParticles.PARTICLE_TYPES.register(modEventBus);
        // 注册gui
        ModMenus.MENU_TYPES.register(modEventBus);
        // 注册全局战利品修饰器
        com.oceastra.oceastra_broom.loot.ModLootModifiers.GLM.register(modEventBus);
        //注册网络包注册事件
        modEventBus.addListener(PacketRegister::register);
        // Register our mod's ModConfigSpec so that FML can create and load the config file for us
        modContainer.registerConfig(ModConfig.Type.SERVER, Config.SPEC);
        modEventBus.addListener(this::commonSetup);
        // 注册数据生成事件，用于执行 runData 生成模型文件，mod发布的时候根本不需要这东西
        modEventBus.addListener(this::gatherData);

        // 玩家登录时同步服务端配置到客户端
        NeoForge.EVENT_BUS.addListener(PlayerEvent.PlayerLoggedInEvent.class, event -> {
            if (event.getEntity() instanceof ServerPlayer serverPlayer) {
                var packet = new S2CConfigSyncPacket(
                        Config.CHECK_INTERVAL.getAsInt(),
                        Config.MAX_HORIZONTAL_SPEED.get(),
                        Config.ACC_LINEAR_FACTOR.get(),
                        Config.ACC_ANGULAR_FACTOR.get()
                );
                serverPlayer.connection.send(packet);
            }
        });

        // 服务端启动时初始化配置缓存（此时 SERVER 配置已加载）
        // 远程客户端不触发此事件，ClientConfigHolder 保持默认值，后续由同步包覆盖
        NeoForge.EVENT_BUS.addListener(ServerAboutToStartEvent.class, event ->
                ClientConfigHolder.initFromConfig()
        );
    }

    private void commonSetup(FMLCommonSetupEvent event) {
    }

    public void gatherData(final GatherDataEvent event) {
        var generator = event.getGenerator();
        var packOutput = generator.getPackOutput();
        var existingFileHelper = event.getExistingFileHelper();
        var lookupProvider = event.getLookupProvider();
        // 添加方块模型生成器
        generator.addProvider(event.includeClient(), new ModBlockStateProvider(packOutput, MODID, existingFileHelper));
        // 添加物品模型生成器
        generator.addProvider(event.includeClient(), new ModItemModelProvider(packOutput, MODID, existingFileHelper));
        // 添加配方生成器
        generator.addProvider(event.includeClient(), new ModRecipeProvider(packOutput, lookupProvider));
    }
}
