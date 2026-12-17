package com.oceastra.oceastra_broom.item;

import com.oceastra.oceastra_broom.entity.BroomEntity;
import com.oceastra.oceastra_broom.gui.BroomMenuProvider;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;

import java.util.Arrays;
import java.util.UUID;

public class BroomItem extends Item {
    private static final String KEY_BROOM_UUID = "BroomUUID";
    private static final String KEY_SIT_MODE = "SitMode";
    private static final String KEY_HOVER_MODE = "HoverMode";
    private static final String KEY_EFFECT_MODE = "EffectMode";

    public BroomItem(Item.Properties properties) {
        super(properties);
    }

    public static UUID getBroomUUID(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();

        // 尝试获取 DataComponent 的 "BroomUUID"
        return tag.contains(KEY_BROOM_UUID) ? tag.getUUID(KEY_BROOM_UUID) : null;
    }

    public static void setBroomUUID(ItemStack stack, UUID uuid) {
        // 获取 CustomData 组件中的 DataComponent 副本
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();

        tag.putUUID(KEY_BROOM_UUID, uuid);
        // 将修改后的 DataComponent 写回物品堆
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    // 缺少字段时传给 fromId 一个无效序号，避免把未设置的模式当作第 0 项。
    private static int readModeId(ItemStack stack, String key) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return tag.contains(key) ? tag.getInt(key) : -1;
    }

    private static void writeMode(ItemStack stack, String key, Enum<?> mode) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putInt(key, mode.ordinal());
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    public static BroomEntity.SitMode getBroomSitMode(ItemStack stack) {
        return BroomEntity.SitMode.fromId(readModeId(stack, KEY_SIT_MODE));
    }

    public static void setBroomSitMode(ItemStack stack, BroomEntity.SitMode mode) {
        writeMode(stack, KEY_SIT_MODE, mode);
    }

    public static BroomEntity.HoverMode getBroomHoverMode(ItemStack stack) {
        return BroomEntity.HoverMode.fromId(readModeId(stack, KEY_HOVER_MODE));
    }

    public static void setBroomHoverMode(ItemStack stack, BroomEntity.HoverMode mode) {
        writeMode(stack, KEY_HOVER_MODE, mode);
    }

    public static BroomEntity.EffectMode getBroomEffectMode(ItemStack stack) {
        return BroomEntity.EffectMode.fromId(readModeId(stack, KEY_EFFECT_MODE));
    }

    public static void setBroomEffectMode(ItemStack stack, BroomEntity.EffectMode mode) {
        writeMode(stack, KEY_EFFECT_MODE, mode);
    }

    public static float getBroomYRot(ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        float yRot = 0f;
        if(tag.contains("YRot")) {
            yRot = tag.getFloat("YRot");
        }
        return yRot;
    }

    public static void setBroomYRot(ItemStack stack, float yRot) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        tag.putFloat("YRot", yRot);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    // === 容器物品存取（数组形式） ===
    private static final String KEY_CONTAINER_ITEMS = "ContainerItems";

    public static ItemStack[] getBroomContainerItems(RegistryAccess registryAccess, ItemStack stack) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        return readContainerItems(registryAccess, tag);
    }

    public static void setBroomContainerItems(RegistryAccess registryAccess, ItemStack stack, ItemStack[] items) {
        CompoundTag tag = stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        writeContainerItems(registryAccess, tag, items);
        stack.set(DataComponents.CUSTOM_DATA, CustomData.of(tag));
    }

    /** 读取容器物品，按 Slot 索引还原到对应位置。 */
    public static ItemStack[] readContainerItems(RegistryAccess registryAccess, CompoundTag tag) {
        ItemStack[] items = new ItemStack[BroomEntity.STORED_CONTAINER_SIZE];
        Arrays.fill(items, ItemStack.EMPTY);
        ListTag list = tag.getList(KEY_CONTAINER_ITEMS, Tag.TAG_COMPOUND);
        for (int i = 0; i < list.size(); i++) {
            CompoundTag slotTag = list.getCompound(i);
            int slot = slotTag.getInt("Slot");
            if (slot >= 0 && slot < items.length) {
                // 同原版 ContainerHelper.loadAllItems，解析时不用移除 Slot。
                items[slot] = ItemStack.parse(registryAccess, slotTag).orElse(ItemStack.EMPTY);
            }
        }
        return items;
    }

    /** 从第 0 槽开始写入容器物品（非空物品附带 Slot 索引，防止重载错位） */
    public static void writeContainerItems(RegistryAccess registryAccess, CompoundTag tag, ItemStack[] items) {
        ListTag list = tag.getList(KEY_CONTAINER_ITEMS, Tag.TAG_COMPOUND);
        // 菜单只传入开放的槽位。先清掉这些槽位的旧物品，保留其余挂件的原始数据。
        list.removeIf(entry -> ((CompoundTag) entry).getInt("Slot") < items.length);
        int insertAt = 0;
        for (int i = 0; i < items.length; i++) {
            if (!items[i].isEmpty()) {
                CompoundTag slotTag = (CompoundTag) items[i].save(registryAccess);
                slotTag.putInt("Slot", i);
                list.add(insertAt++, slotTag);
            }
        }
        tag.put(KEY_CONTAINER_ITEMS, list);
    }

    @Override
    public @NotNull InteractionResultHolder<ItemStack> use(@NotNull Level level, @NotNull Player player, @NotNull InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // 射线追踪，确定放置位置
        HitResult hitResult = getPlayerPOVHitResult(level, player, ClipContext.Fluid.ANY);
        Vec3 placementPos = hitResult.getLocation();
        // 如果鼠标没有指向方块表面，则打开gui
        if (hitResult.getType() != HitResult.Type.BLOCK) {
            // 服务端：打开菜单
            if (!player.level().isClientSide) {
                int slotIndex;
                // 槽位索引
                if(hand == InteractionHand.MAIN_HAND) {
                    slotIndex = player.getInventory().selected;
                } else {
                    // 暂时没有做副手的槽位
                    slotIndex = 255;
                }
                // 提供当前扫帚所在slot的索引用于锁定
                player.openMenu(new BroomMenuProvider(stack, slotIndex));
            }
            return InteractionResultHolder.success(stack);
        }

        if(level instanceof ServerLevel serverLevel && player instanceof ServerPlayer serverPlayer) {
            // 生成扫帚实体
            BroomEntity broom = BroomEntity.createBroomEntity(serverLevel, serverPlayer, stack, placementPos);
            // 碰撞检测，确保不卡墙
            if (!level.noCollision(broom, broom.getBoundingBox().inflate(-0.1))) {
                // return以后broom自动销毁
                return InteractionResultHolder.fail(stack);
            }
            // 在服务端添加实体到世界
            level.addFreshEntity(broom);
            // 生存模式消耗物品
            if (!player.getAbilities().instabuild) {
                stack.shrink(1);
            }
            // 暂时创造也消耗 方便测试
            else {
                stack.shrink(1);
            }
        }

        player.awardStat(Stats.ITEM_USED.get(this));
        return InteractionResultHolder.sidedSuccess(stack, level.isClientSide());
    }
}
