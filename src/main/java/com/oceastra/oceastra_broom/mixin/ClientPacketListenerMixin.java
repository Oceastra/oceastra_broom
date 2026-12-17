package com.oceastra.oceastra_broom.mixin;

import com.oceastra.oceastra_broom.ModKeys;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin(ClientPacketListener.class)
public abstract class ClientPacketListenerMixin {
    // 原版只在本地玩家刚上车时构造提示，屏幕和旁白共用同一个文本。
    @ModifyArg(
            method = "handleSetEntityPassengersPacket",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/network/chat/Component;translatable(Ljava/lang/String;[Ljava/lang/Object;)Lnet/minecraft/network/chat/MutableComponent;"
            ),
            index = 1
    )
    private Object[] oceastra_broom$dismountKey(Object[] arguments) {
        var player = Minecraft.getInstance().player;
        if (player != null && player.getVehicle() instanceof BroomEntity) {
            return new Object[]{ModKeys.keyDismount.getTranslatedKeyMessage()};
        }
        return arguments;
    }
}
