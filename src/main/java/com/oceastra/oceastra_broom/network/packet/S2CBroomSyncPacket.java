package com.oceastra.oceastra_broom.network.packet;

import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record S2CBroomSyncPacket(int entityId, float zRot, float pendantPitch, float pendantRoll) implements CustomPacketPayload {
    public static final Type<S2CBroomSyncPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "s2c_broom_sync"));

    public static final StreamCodec<ByteBuf, S2CBroomSyncPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, S2CBroomSyncPacket::entityId,
            ByteBufCodecs.FLOAT, S2CBroomSyncPacket::zRot,
            ByteBufCodecs.FLOAT, S2CBroomSyncPacket::pendantPitch,
            ByteBufCodecs.FLOAT, S2CBroomSyncPacket::pendantRoll,
            S2CBroomSyncPacket::new                                 // 构造方法引用
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final S2CBroomSyncPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            Entity entity = context.player().level().getEntity(payload.entityId);
            if (entity instanceof BroomEntity broom) {
                // 丢弃自己发给自己的包
                if(broom.isControlledByLocalInstance()) {
                    return;
                }
                broom.myLerpTo(payload.zRot());
                broom.pendantPitch = payload.pendantPitch;
                broom.pendantRoll = payload.pendantRoll;
            }
        });
    }
}
