package com.oceastra.oceastra_broom.network.packet;

// 1. 导入必要的类

import com.oceastra.oceastra_broom.ModItems;
import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import com.oceastra.oceastra_broom.gui.BroomMenuProvider;
import com.oceastra.oceastra_broom.item.BellItem;
import com.oceastra.oceastra_broom.util.ModUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.handling.IPayloadContext;

import java.util.Objects;

// 2. 创建一个 record 并实现 CustomPacketPayload 接口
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

    // TYPE 常量，作为此 Payload 的唯一标识
    public static final CustomPacketPayload.Type<C2SModKeyPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "c2s_key"));

    // STREAM_CODEC，用于序列化和反序列化数据
    // StreamCodec.composite 方法接收“编码器”和“解码器”的参数对
    public static final StreamCodec<ByteBuf, C2SModKeyPacket> STREAM_CODEC = StreamCodec.composite(
            // ByteBufCodecs.STRING_UTF8, NormalInputPayload::message, // 编码/解码 message 字段
            ByteBufCodecs.BYTE, C2SModKeyPacket::value,      // 编码/解码 value 字段
            C2SModKeyPacket::new                                 // 构造方法引用
    );

    // 5. 必须实现的 type() 方法，返回 TYPE 标识
    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    // 处理方法，签名必须为 (payload, context)
    public static void handle(final C2SModKeyPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            // 获取发送此数据包的玩家
            if (context.player() instanceof ServerPlayer player && context.player().level() instanceof ServerLevel level) {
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