package com.oceastra.oceastra_broom.mixin;

import com.oceastra.oceastra_broom.ModKeys;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientCommonPacketListenerImpl;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.CommonListenerCookie;
import net.minecraft.network.Connection;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundSetPassengersPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

// 用于注入改写玩家骑上扫帚时的 “按shift脱离” 提示
@Mixin({ClientPacketListener.class})
public abstract class ClientPacketListenerMixin extends ClientCommonPacketListenerImpl {
    @Shadow
    private ClientLevel level;

    protected ClientPacketListenerMixin(Minecraft minecraft, Connection connection, CommonListenerCookie commonListenerCookie) {
        super(minecraft, connection, commonListenerCookie);
    }

    @Inject(
            method = {"handleSetEntityPassengersPacket"},
            at = {@At("RETURN")}    // ← 方法执行完 RETURN 时才注入
    )
    void oceastra_broom$handleSetEntityPassengersPacket(ClientboundSetPassengersPacket packet, CallbackInfo ci) {
        if (this.level.getEntity(packet.getVehicle()) instanceof BroomEntity) {
            // 此时原始方法已经完整执行完毕，乘客列表已同步
            // 我们只是来改一下提示文字
            Component component = Component.translatable("mount.onboard",
                    new Object[]{ModKeys.keyDismount.getTranslatedKeyMessage()});
            this.minecraft.gui.setOverlayMessage(component, false);
        }
    }
    /* ↑↑↑改为注入到最后面覆盖这条消息，增强兼容性
    @Inject(
            method = {"handleSetEntityPassengersPacket"},
            at = {@At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/Gui;setOverlayMessage(Lnet/minecraft/network/chat/Component;Z)V"
            )},
            cancellable = true
    )
    void oceastra_broom$handleSetEntityPassengersPacket(ClientboundSetPassengersPacket packet, CallbackInfo ci) {
        if (this.level.getEntity(packet.getVehicle()) instanceof BroomEntity) {
            Component component = Component.translatable("mount.onboard", new Object[]{ModKeys.keyDismount.getTranslatedKeyMessage()});
            this.minecraft.gui.setOverlayMessage(component, false);
            this.minecraft.getNarrator().sayNow(component);
            ci.cancel();
        }
    }*/
}
