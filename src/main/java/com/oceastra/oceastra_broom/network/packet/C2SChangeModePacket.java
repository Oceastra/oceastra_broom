package com.oceastra.oceastra_broom.network.packet;

import com.oceastra.oceastra_broom.entity.BroomEntity;
import com.oceastra.oceastra_broom.gui.BroomMenu;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import static com.oceastra.oceastra_broom.ModMain.LOGGER;
import static com.oceastra.oceastra_broom.ModMain.MODID;

public class C2SChangeModePacket implements CustomPacketPayload {
    public static final Type<C2SChangeModePacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(MODID, "c2s_chmod"));

    private final byte data;

    public byte getData() {
        return data;
    }

    public C2SChangeModePacket(byte data) {
        this.data = data;
    }

    public C2SChangeModePacket(BroomEntity.SitMode mode) {
        // SitMode 高位为0
        this.data = (byte) mode.ordinal();
    }

    public C2SChangeModePacket(BroomEntity.HoverMode mode) {
        // HoverMode 高位为1
        this.data = (byte) (0x80 | mode.ordinal());
    }

    public C2SChangeModePacket(BroomEntity.EffectMode mode) {
        // EffectMode 高两位为11（bit7=1, bit6=1），低6位存序号（值 0-3）
        this.data = (byte) (0xC0 | mode.ordinal());
    }

    public static final StreamCodec<ByteBuf, C2SChangeModePacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.BYTE, C2SChangeModePacket::getData,
            C2SChangeModePacket::new
    );

    @Override
    public @NotNull Type<C2SChangeModePacket> type() {
        return TYPE;
    }

    public static void handle(final C2SChangeModePacket packet, final IPayloadContext context) {
        context.enqueueWork(() -> {
            var openingMenu = context.player().containerMenu;
            if (openingMenu instanceof BroomMenu menu) {
                // 提取出来，确保三个枚举型都不超过63种类
                if ((packet.data & 0xC0) == 0xC0) {
                    // EffectMode: 高两位 = 11
                    int index = packet.data & 0x3F;
                    // 要判断范围以防止恶意客户端使服务器崩溃
                    if (index >= BroomEntity.EffectMode.values().length) {
                        LOGGER.warn("Invalid {} packet", TYPE);
                        return;
                    }
                    menu.setEffectMode(BroomEntity.EffectMode.values()[index]);
                } else if ((packet.data & 0x80) == 0) {
                    // SitMode: bit7 = 0
                    int index = packet.data & 0x3F;
                    if (index >= BroomEntity.SitMode.values().length) {
                        LOGGER.warn("Invalid {} packet", TYPE);
                        return;
                    }
                    menu.setSitMode(BroomEntity.SitMode.values()[index]);
                } else {
                    // HoverMode: bit7 = 1, bit6 = 0
                    int index = packet.data & 0x3F;
                    if (index >= BroomEntity.HoverMode.values().length) {
                        LOGGER.warn("Invalid {} packet", TYPE);
                        return;
                    }
                    menu.setHoverMode(BroomEntity.HoverMode.values()[index]);
                }
            }
        });
    }
}

