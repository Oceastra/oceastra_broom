package com.oceastra.oceastra_broom;

import com.mojang.blaze3d.platform.InputConstants;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import com.oceastra.oceastra_broom.network.packet.C2SBroomActionPacket;
import com.oceastra.oceastra_broom.network.packet.C2SDismountPacket;
import com.oceastra.oceastra_broom.network.packet.C2SModKeyPacket;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

// 用于监听客户端输入事件
@EventBusSubscriber(modid = ModMain.MODID, value = Dist.CLIENT)
public class ModKeys {
    // 请确保此类仅在客户端注册
    @SubscribeEvent
    public static void registerBindings(RegisterKeyMappingsEvent event) {
        event.register(keyDescend);
        event.register(keyAscend);
        event.register(keyDismount);
        event.register(keyMenu);
        event.register(keyBroomAction);
    }

    // 使用InputEvent.Key可以避免轮询，只在有键盘输入的时候被调用，但可能会导致手柄玩家无法操控
    @SubscribeEvent
    public static void onKeyInput(final InputEvent.Key event) {
        // 暂时用不到松开按键的包，只在按下时处理。
        if (event.getAction() != GLFW.GLFW_PRESS) return;

        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        // 有界面打开时（箱子、聊天栏、背包等）不响应扫帚操作
        if (mc.screen != null) return;

        // 玩家死亡、睡觉、旁观者不响应操作
        if (player.isDeadOrDying() || player.isSleeping() || player.isSpectator()) return;

        // 保留独立判断，同一个键可以绑定多个操作。
        int key = event.getKey();
        if (key == keyDismount.getKey().getValue() && player.getVehicle() instanceof BroomEntity broom) {
            var movement = broom.getDeltaMovement();
            PacketDistributor.sendToServer(new C2SDismountPacket(movement.x(), movement.y(), movement.z()));
        }
        if (key == keyMenu.getKey().getValue()) {
            // 这里也可以多判断一下是否骑乘扫帚，减少数据包
            var menu = new C2SModKeyPacket.ModKeyEvent(C2SModKeyPacket.ModKeyEvent.Type.MENU, true);
            PacketDistributor.sendToServer(C2SModKeyPacket.pack(menu));
        }
        if (key == keyBroomAction.getKey().getValue()) {
            PacketDistributor.sendToServer(new C2SBroomActionPacket());
        }
    }

    // 所有可以配置的按键
    public static final KeyMapping keyDescend = createKey("descend", GLFW.GLFW_KEY_LEFT_SHIFT);
    public static final KeyMapping keyAscend = createKey("ascend", GLFW.GLFW_KEY_SPACE);
    public static final KeyMapping keyDismount = createKey("dismount", GLFW.GLFW_KEY_C);
    public static final KeyMapping keyMenu = createKey("menu", GLFW.GLFW_KEY_V);
    public static final KeyMapping keyBroomAction = createKey("broom_action", GLFW.GLFW_KEY_R);

    // 按键描述和分类的语言化键会在控制界面显示。默认按键使用跨平台的 KEYSYM。
    private static KeyMapping createKey(String name, int defaultKey) {
        return new KeyMapping(
                "key." + ModMain.MODID + "." + name,
                KeyConflictContext.IN_GAME,
                KeyModifier.NONE,
                InputConstants.Type.KEYSYM,
                defaultKey,
                "key.categories." + ModMain.MODID
        );
    }
}
