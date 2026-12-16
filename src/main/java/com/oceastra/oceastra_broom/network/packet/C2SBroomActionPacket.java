package com.oceastra.oceastra_broom.network.packet;

import com.oceastra.oceastra_broom.item.BroomItem;
import com.oceastra.oceastra_broom.ModItems;
import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import com.oceastra.oceastra_broom.item.BellItem;
import com.oceastra.oceastra_broom.util.ModUtils;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

import java.util.Objects;
import java.util.UUID;

/**
 * C2S 扫帚动作包 — 合并召唤/回收逻辑。
 * <p>
 * 由 R 键或右键铃铛触发，服务端根据上下文决定行为：
 * <ul>
 *   <li>骑乘中 → 回收扫帚为物品进背包</li>
 *   <li>已部署 → 回收扫帚为物品进背包</li>
 *   <li>背包里 → 部署扫帚并骑上去</li>
 * </ul>
 */
public record C2SBroomActionPacket() implements CustomPacketPayload {

    public static final Type<C2SBroomActionPacket> TYPE =
            new Type<>(ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "c2s_broom_action"));

    public static final StreamCodec<ByteBuf, C2SBroomActionPacket> STREAM_CODEC =
            StreamCodec.unit(new C2SBroomActionPacket());

    @Override
    public @NotNull Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static void handle(final C2SBroomActionPacket payload, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (!(context.player() instanceof ServerPlayer player)
                    || !(player.level() instanceof ServerLevel level)) return;

            // 传入null让函数自己去玩家背包中找铃铛
            BellItem.trySummonOrRecall(player, level, null);
        });
    }
}
