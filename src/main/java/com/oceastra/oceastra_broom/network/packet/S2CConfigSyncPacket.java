package com.oceastra.oceastra_broom.network.packet;

import com.oceastra.oceastra_broom.ClientConfigHolder;
import com.oceastra.oceastra_broom.ModMain;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.handling.IPayloadContext;

/**
 * 服务端 → 客户端：同步服务端配置值。
 * <p>
 * 在 {@link net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent}
 * 触发时发送，客户端收到后写入 {@link ClientConfigHolder}。
 */
public record S2CConfigSyncPacket(int checkInterval, double maxHorizontalSpeed,
                                  double accLinearFactor, double accAngularFactor) implements CustomPacketPayload {

    public static final Type<S2CConfigSyncPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "s2c_config_sync"));

    public static final StreamCodec<ByteBuf, S2CConfigSyncPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, S2CConfigSyncPacket::checkInterval,
            ByteBufCodecs.DOUBLE, S2CConfigSyncPacket::maxHorizontalSpeed,
            ByteBufCodecs.DOUBLE, S2CConfigSyncPacket::accLinearFactor,
            ByteBufCodecs.DOUBLE, S2CConfigSyncPacket::accAngularFactor,
            S2CConfigSyncPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final S2CConfigSyncPacket payload, final IPayloadContext context) {
        context.enqueueWork(() ->
                ClientConfigHolder.syncFromServer(
                        payload.checkInterval(),
                        payload.maxHorizontalSpeed(),
                        payload.accLinearFactor(),
                        payload.accAngularFactor()
                )
        );
    }
}
