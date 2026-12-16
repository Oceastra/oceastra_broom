package com.oceastra.oceastra_broom.item;

import com.oceastra.oceastra_broom.ModItems;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import com.oceastra.oceastra_broom.network.packet.C2SBroomActionPacket;
import com.oceastra.oceastra_broom.util.ModUtils;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import java.util.List;
import java.util.Objects;
import java.util.UUID;

public class BellItem extends Item {
    public BellItem(Properties itemProperties) {
        super(itemProperties);
    }

    public static void setBroomUUID(ItemStack stack, UUID uuid) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putUUID("BroomUUID", uuid);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static UUID getBroomUUID(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.contains("BroomUUID")) {
            return tag.getUUID("BroomUUID");
        } else {
            return null;
        }
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag tooltipFlag) {
        UUID uuid = getBroomUUID(stack);
        if (uuid != null) {
            tooltipComponents.add(Component.translatable("item.oceastra_broom.bell.tooltip.bound",
                    uuid.toString()));
        } else {
            tooltipComponents.add(Component.translatable("item.oceastra_broom.bell.tooltip.unbound"));
        }
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            if(trySummonOrRecall(serverPlayer, serverLevel, stack)) {
                return InteractionResultHolder.success(stack);
            } else {
                return InteractionResultHolder.fail(stack);
            }
        } else {
            return InteractionResultHolder.success(stack);
        }
    }

    public static boolean trySummonOrRecall(@NotNull ServerPlayer player, @NotNull ServerLevel level, @Nullable ItemStack bell) {
        // 玩家空闲检查（死亡/睡觉/旁观者/界面打开时不响应）
        if (!ModUtils.isPlayerIdle(player)) return false;

        Inventory inv = player.getInventory();

        // === 1. 找铃铛拿 UUID ===
        // 铃铛和UUID是一定要有的，所以找不到就return false
        if (bell == null) {
            bell = findFirst(inv, ModItems.BELL_ITEM.get());
        }
        if (bell == null) {
            // 如果找不到铃铛
            return false;
        }
        UUID uuid = BellItem.getBroomUUID(bell);
        if (uuid == null) {
            // 如果铃铛未绑定
            return false;
        }

        // === 2. 已部署实体 → 回收 ===
        Entity entity = level.getEntity(uuid);
        if (entity instanceof BroomEntity deployedBroom && deployedBroom.isAlive()) {
            recallToItem(level, player, deployedBroom);
            return true;
        }

        // === 3. 从背包找扫帚物品 → 部署并骑上 ===
        ItemStack broomStack = findBroom(inv, uuid);
        if (broomStack != null) {
            deployAndRide(level, player, broomStack);
            return true;
        }
        return false;
    }

    private static void recallToItem(ServerLevel level, ServerPlayer player, BroomEntity broom) {
        ItemStack stack = broom.toItemStack();
        if (!player.getInventory().add(stack)) {
            ItemEntity item = new ItemEntity(level, player.getX(), player.getY(), player.getZ(), stack);
            item.setDefaultPickUpDelay();
            level.addFreshEntity(item);
        }
        player.stopRiding();
        broom.discard();
    }

    private static void deployAndRide(ServerLevel level, ServerPlayer player, ItemStack broomStack) {
        // 扫帚尺寸 0.9×0.25，半高 0.125；置于玩家偏下半格，使扫帚底部贴地
        Vec3 spawnPos = player.position().add(0, 0.125D, 0);
        BroomEntity broom = BroomEntity.createBroomEntity(level, player, broomStack, spawnPos);
        if (broom == null) return;
        // 只有通过快捷键召唤的才加载物品中保存的YRot
        // 默认YRot为 player.getYRot() - 90f
        broom.setYRot(BroomItem.getBroomYRot(broomStack));

        // 只做方块碰撞检测，因为要放到玩家脚底下所以几乎一定会和玩家判定碰撞
        if (!level.noBlockCollision(broom, broom.getBoundingBox().inflate(-0.1))) {
            return;
        }

        level.addFreshEntity(broom);
        player.startRiding(broom);
        broomStack.shrink(1);
    }

    /**
     * 在背包中找第一个指定物品
     */
    private static ItemStack findFirst(Inventory inv, Item target) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (!stack.isEmpty() && stack.is(target)) {
                return stack;
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * 在背包中找扫帚，必须匹配 UUID
     */
    private static @Nullable ItemStack findBroom(Inventory inv, UUID targetUUID) {
        for (int i = 0; i < inv.getContainerSize(); i++) {
            ItemStack stack = inv.getItem(i);
            if (stack.isEmpty() || !stack.is(ModItems.BROOM_ITEM)) continue;
            if (targetUUID != null && Objects.equals(BroomItem.getBroomUUID(stack), targetUUID)) {
                return stack; // 找到了
            }
        }
        return null;
    }
}
