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
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;

        // 有界面打开时（箱子、聊天栏、背包等）不响应扫帚操作
        if (mc.screen != null) return;

        // 玩家死亡、睡觉、旁观者不响应操作
        if (player.isDeadOrDying() || player.isSleeping() || player.isSpectator()) return;

        if (event.getKey() == keyDismount.getKey().getValue()) {
            // 这里也可以多判断一下是否骑乘扫帚，减少数据包
            if (event.getAction() == GLFW.GLFW_PRESS) {
                if (player.getVehicle() instanceof BroomEntity broom) {
                    PacketDistributor.sendToServer(new C2SDismountPacket(broom.getDeltaMovement().x(), broom.getDeltaMovement().y(), broom.getDeltaMovement().z()));
                }
            }
            /* 暂时用不到松开按键的包
            else if(event.getAction() == GLFW.GLFW_RELEASE) {
                PacketDistributor.sendToServer(C2SModKeyPacket.pack(new ModKeyEvent(ModKeyEvent.Type.DISMOUNT, false)));
            }*/
        }
        if (event.getKey() == keyMenu.getKey().getValue()) {
            // 这里也可以多判断一下是否骑乘扫帚，减少数据包
            if (event.getAction() == GLFW.GLFW_PRESS) {
                PacketDistributor.sendToServer(C2SModKeyPacket.pack(new C2SModKeyPacket.ModKeyEvent(C2SModKeyPacket.ModKeyEvent.Type.MENU, true)));
            }
        }
        if (event.getKey() == keyBroomAction.getKey().getValue()) {
            if (event.getAction() == GLFW.GLFW_PRESS) {
                PacketDistributor.sendToServer(new C2SBroomActionPacket());
            }
        }

    }

    // 所有可以配置的按键
    public static final KeyMapping keyDescend = new KeyMapping(
            // 1. 按键描述的语言化键 (用于在控制界面显示)
            "key.oceastra_broom.descend",
            // 2. 冲突上下文 (决定该按键在何时生效，避免冲突)
            KeyConflictContext.IN_GAME,
            // 3. 修饰键 (如 SHIFT, CTRL, ALT 或 NONE)
            KeyModifier.NONE,
            // 4. 输入类型 (推荐使用跨平台的 KEYSYM)
            InputConstants.Type.KEYSYM,
            // 5. 默认按键 (GLFW 键值，这里以 P 键为例)
            GLFW.GLFW_KEY_LEFT_SHIFT,
            // 6. 按键分类的语言化键 (在控制界面中显示)
            "key.categories.oceastra_broom"
    );
    public static final KeyMapping keyAscend = new KeyMapping(
            "key.oceastra_broom.ascend",
            KeyConflictContext.IN_GAME,
            KeyModifier.NONE,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_SPACE,
            "key.categories.oceastra_broom"
    );
    public static final KeyMapping keyDismount = new KeyMapping(
            "key.oceastra_broom.dismount",
            KeyConflictContext.IN_GAME,
            KeyModifier.NONE,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_C,
            "key.categories.oceastra_broom"
    );
    public static final KeyMapping keyMenu = new KeyMapping(
            "key.oceastra_broom.menu",
            KeyConflictContext.IN_GAME,
            KeyModifier.NONE,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_V,
            "key.categories.oceastra_broom"
    );
    public static final KeyMapping keyBroomAction = new KeyMapping(
            "key.oceastra_broom.broom_action",
            KeyConflictContext.IN_GAME,
            KeyModifier.NONE,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.oceastra_broom"
    );
}
