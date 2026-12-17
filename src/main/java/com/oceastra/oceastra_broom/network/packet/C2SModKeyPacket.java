package com.oceastra.oceastra_broom.network.packet;

import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import com.oceastra.oceastra_broom.gui.BroomMenuProvider;
import com.oceastra.oceastra_broom.util.ModUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Objects;

public record C2SModKeyPacket(byte value) implements CustomPacketPayload {

    public static class ModKeyEvent {
        public enum Type {
            DISMOUNT, MENU, SUMMON, RECALL
        }

        Type key;
        boolean isDown;

        public ModKeyEvent(Type key, boolean isDown) {
            this.key = key;
            this.isDown = isDown;
        }
    }

    public static C2SModKeyPacket pack(ModKeyEvent key) {
        // 第1位存储是否按下
        byte value = key.isDown ? (byte) 0x80 : 0x00;
        // 后7位存储按键种类，总共能存储128种，完全足够了
        value |= (byte) key.key.ordinal();
        return new C2SModKeyPacket(value);
    }

    public static ModKeyEvent parse(C2SModKeyPacket payload) {
        ModKeyEvent.Type key = ModKeyEvent.Type.values()[payload.value() & 0x7F];
        boolean isDown = (payload.value() & 0x80) > 0;
        return new ModKeyEvent(key, isDown);
    }

    public static final CustomPacketPayload.Type<C2SModKeyPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "c2s_key"));

    public static final StreamCodec<ByteBuf, C2SModKeyPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BYTE, C2SModKeyPacket::value,
            C2SModKeyPacket::new
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final C2SModKeyPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            // 获取发送此数据包的玩家
            if (context.player() instanceof ServerPlayer player && player.level() instanceof ServerLevel) {
                // 玩家空闲检查（死亡/睡觉/旁观者/界面打开时不响应）
                if (!ModUtils.isPlayerIdle(player)) return;

                ModKeyEvent event = C2SModKeyPacket.parse(payload);
                if (Objects.requireNonNull(event.key) == ModKeyEvent.Type.MENU) {
                    if (event.isDown) {
                        Entity vehicle = player.getVehicle();
                        if (vehicle instanceof BroomEntity broom) {
                            player.openMenu(new BroomMenuProvider(broom));
                        }
                    }
                }
            }
        });
    }
}
