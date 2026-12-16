package com.oceastra.oceastra_broom.network.packet;

import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record C2SBroomSyncPacket(int entityId, float zRot, float pendantRoll, float pendantPitch) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<C2SBroomSyncPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "c2s_broom_sync"));

    public static final StreamCodec<ByteBuf, C2SBroomSyncPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, C2SBroomSyncPacket::entityId,
            ByteBufCodecs.FLOAT, C2SBroomSyncPacket::zRot,
            ByteBufCodecs.FLOAT, C2SBroomSyncPacket::pendantPitch,
            ByteBufCodecs.FLOAT, C2SBroomSyncPacket::pendantRoll,
            C2SBroomSyncPacket::new                                 // 构造方法引用
    );

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final C2SBroomSyncPacket payload, final IPayloadContext context) {
        context.enqueueWork(()->{
            Entity entity = context.player().level().getEntity(payload.entityId);
            if (entity instanceof BroomEntity broom && broom.level() instanceof ServerLevel level) {
                // 服务端无需插值
                broom.setZRot(payload.zRot());

                // 把扫帚的额外同步广播给所有在追踪这个扫帚的玩家，客户端自己判断自己是不是操控者
                PacketDistributor.sendToPlayersTrackingEntity(broom, new S2CBroomSyncPacket(payload.entityId, payload.zRot, payload.pendantPitch, payload.pendantRoll));

                /*
                ServerPlayer controller = null;
                if(broom.isVehicle()) {
                    Entity rider = broom.getControllingPassenger();
                    if(rider instanceof ServerPlayer) {
                        controller = (ServerPlayer) rider;
                    }
                }

                // 把扫帚的额外同步数据广播给扫帚附近的除了操作者的所有玩家

                PacketDistributor.sendToPlayersNear(level,
                        controller,
                        broom.getX(),
                        broom.getY(),
                        broom.getZ(),
                        EXTRA_SYNC_DISTRIBUTE_DISTANCE,
                        new S2CBroomSyncPacket(payload.entityId, payload.zRot));
                        */
            }
        });
    }
}
