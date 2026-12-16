package com.oceastra.oceastra_broom.network.packet;

import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import com.oceastra.oceastra_broom.util.ModUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record C2SDismountPacket(double speedX, double speedY, double speedZ) implements CustomPacketPayload {
    public static final Type<C2SDismountPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "c2s_dismount"));

    public static final StreamCodec<ByteBuf, C2SDismountPacket> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, C2SDismountPacket::speedX,
            ByteBufCodecs.DOUBLE, C2SDismountPacket::speedY,
            ByteBufCodecs.DOUBLE, C2SDismountPacket::speedZ,
            C2SDismountPacket::new
    );

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final C2SDismountPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                Entity vehicle = player.getVehicle();

                if (!ModUtils.isPlayerIdle(player)) return;

                if (vehicle instanceof BroomEntity broom) {
                    player.stopRiding();
                    if (broom.getHoverMode() == BroomEntity.HoverMode.NEVER) {
                        // 只有不启用悬浮模式才保留惯性
                        broom.setDeltaMovement(payload.speedX, payload.speedY, payload.speedZ);
                    }
                    PacketDistributor.sendToPlayersTrackingEntity(broom, new S2CBroomSyncPacket(broom.getId(), broom.getZRot(), broom.pendantPitch, broom.pendantRoll));
                }
            }
        });
    }
}

