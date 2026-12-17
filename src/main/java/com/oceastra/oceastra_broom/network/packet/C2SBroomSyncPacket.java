package com.oceastra.oceastra_broom.network.packet;

import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record C2SBroomSyncPacket(int entityId, float zRot, float pendantRoll, float pendantPitch) implements CustomPacketPayload {
    public static final CustomPacketPayload.Type<C2SBroomSyncPacket> TYPE =
            new CustomPacketPayload.Type<>(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "c2s_broom_sync"));

    // 保留旧版实际发出的顺序。C2S 先侧倾再俯仰，S2C 先俯仰再侧倾。
    public static final StreamCodec<ByteBuf, C2SBroomSyncPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.INT, C2SBroomSyncPacket::entityId,
            ByteBufCodecs.FLOAT, C2SBroomSyncPacket::zRot,
            ByteBufCodecs.FLOAT, C2SBroomSyncPacket::pendantRoll,
            ByteBufCodecs.FLOAT, C2SBroomSyncPacket::pendantPitch,
            C2SBroomSyncPacket::new
    );

    public static C2SBroomSyncPacket fromBroom(BroomEntity broom) {
        return new C2SBroomSyncPacket(broom.getId(), broom.getZRot(), broom.pendantRoll, broom.pendantPitch);
    }

    @Override
    public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final C2SBroomSyncPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            // 排队期间可能已下车或换乘，执行时以服务端当前的操控关系为准。
            if (!(context.player() instanceof ServerPlayer player)
                    || !(player.getVehicle() instanceof BroomEntity broom)
                    || broom.getId() != payload.entityId()
                    || broom.getControllingPassenger() != player
                    || broom.isRemoved() || broom.level() != player.level()) {
                return;
            }
            if (!Float.isFinite(payload.zRot()) || !Float.isFinite(payload.pendantPitch()) || !Float.isFinite(payload.pendantRoll())) {
                return;
            }

            broom.setZRot(payload.zRot());
            PacketDistributor.sendToPlayersTrackingEntity(broom, new S2CBroomSyncPacket(
                    broom.getId(), payload.zRot(), payload.pendantPitch(), payload.pendantRoll()));
        });
    }
}
