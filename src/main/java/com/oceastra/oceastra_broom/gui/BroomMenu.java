package com.oceastra.oceastra_broom.gui;

import com.oceastra.oceastra_broom.ModMain;
import com.oceastra.oceastra_broom.ModMenus;
import com.oceastra.oceastra_broom.entity.BroomEntity;
import com.oceastra.oceastra_broom.item.BroomItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BroomMenu extends AbstractContainerMenu {

    /** 菜单当前只开放 1 个挂件槽，存档容量见 {@link BroomEntity#STORED_CONTAINER_SIZE}。 */
    public static final int CONTAINER_SIZE = 1;

    private final Container container;

    public final ItemStack broomItemStack;
    public final BroomEntity broomEntity;

    // ==================== 模式切换 ====================
    public void setSitMode(BroomEntity.SitMode mode) {
        if (this.broomEntity != null) {
            this.broomEntity.setSitMode(mode);
        }
        if (this.broomItemStack != null) {
            BroomItem.setBroomSitMode(this.broomItemStack, mode);
        }
        this.currentSitMode = mode;
    }

    public void setHoverMode(BroomEntity.HoverMode mode) {
        if (this.broomEntity != null) {
            this.broomEntity.setHoverMode(mode);
        }
        if (this.broomItemStack != null) {
            BroomItem.setBroomHoverMode(this.broomItemStack, mode);
        }
        this.currentHoverMode = mode;
    }

    public void setEffectMode(BroomEntity.EffectMode mode) {
        if (this.broomEntity != null) {
            this.broomEntity.setEffectMode(mode);
        }
        if (this.broomItemStack != null) {
            BroomItem.setBroomEffectMode(this.broomItemStack, mode);
        }
        this.currentEffectMode = mode;
    }

    // ==================== 槽位标签配置 ====================
    private static final TagKey<Item> BROOM_PENDANT_TAG = TagKey.create(
            Registries.ITEM,
            ResourceLocation.fromNamespaceAndPath(ModMain.MODID, "oceastra_broom_pendant")
    );

    public BroomEntity.SitMode currentSitMode = BroomEntity.DEFAULT_CONTROL_MODE;
    public BroomEntity.HoverMode currentHoverMode = BroomEntity.DEFAULT_FLOAT_MODE;
    public BroomEntity.EffectMode currentEffectMode = BroomEntity.DEFAULT_EFFECT_MODE;

    // ==================== 构造器 ====================

    /** 服务端构造器 —— 持有真实的物品/实体引用 */
    public BroomMenu(int containerId, Inventory playerInventory,
                     @Nullable ItemStack broomItemStack, @Nullable BroomEntity broomEntity, int slotIndex) {
        super(ModMenus.BROOM_MENU.get(), containerId);
        this.container = new SimpleContainer(CONTAINER_SIZE);
        this.broomItemStack = broomItemStack;
        this.broomEntity = broomEntity;

        // 从数据源加载模式和容器物品
        loadContainerFromSource(playerInventory);

        // 让容器知道有玩家在查看它
        container.startOpen(playerInventory.player);

        // === UniqueSlot 容器槽位（当前仅 1 个挂件槽） ===
        for (int i = 0; i < CONTAINER_SIZE; i++) {
            this.addSlot(new UniqueSlot(container, i, 35, 54 + i * 18, BROOM_PENDANT_TAG));
        }

        // === 玩家背包槽位 ===
        int playerInvStartY = 108;
        for (int row = 0; row < 3; ++row) {
            for (int col = 0; col < 9; ++col) {
                this.addSlot(new Slot(playerInventory, col + row * 9 + 9,
                        8 + col * 18, playerInvStartY + row * 18));
            }
        }

        // === 玩家快捷栏槽位 ===
        int hotbarY = 166;
        for (int col = 0; col < 9; ++col) {
            if (col == slotIndex) {
                this.addSlot(new LockedSlot(playerInventory, col, 8 + col * 18, hotbarY));
            } else {
                this.addSlot(new Slot(playerInventory, col, 8 + col * 18, hotbarY));
            }
        }
    }

    /** 客户端构造器 —— 通过 MenuType + RegistryFriendlyByteBuf 调用 */
    public BroomMenu(int containerId, Inventory playerInventory, RegistryFriendlyByteBuf buf) {
        this(containerId, playerInventory, null, null, buf.readByte());

        this.currentSitMode = BroomEntity.SitMode.fromId(buf.readByte());
        this.currentHoverMode = BroomEntity.HoverMode.fromId(buf.readByte());
        this.currentEffectMode = BroomEntity.EffectMode.fromId(buf.readByte());
    }

    // ==================== 数据存取 ====================

    /** 从绑定源（Entity 或 ItemStack）加载模式和容器物品 */
    private void loadContainerFromSource(Inventory playerInventory) {
        if (broomEntity != null) {
            this.currentSitMode = broomEntity.getSitMode();
            this.currentHoverMode = broomEntity.getHoverMode();
            this.currentEffectMode = broomEntity.getEffectMode();
            int size = broomEntity.getContainerSize();
            for (int i = 0; i < CONTAINER_SIZE && i < size; i++) {
                this.container.setItem(i, broomEntity.getContainerItem(i).copy());
            }
        } else if (broomItemStack != null) {
            this.currentSitMode = BroomItem.getBroomSitMode(broomItemStack);
            this.currentHoverMode = BroomItem.getBroomHoverMode(broomItemStack);
            this.currentEffectMode = BroomItem.getBroomEffectMode(broomItemStack);
            ItemStack[] items = BroomItem.getBroomContainerItems(
                    playerInventory.player.level().registryAccess(), broomItemStack);
            for (int i = 0; i < CONTAINER_SIZE && i < items.length; i++) {
                this.container.setItem(i, items[i]);
            }
        }
    }

    /** 将容器物品保存回绑定源（Entity 或 ItemStack） */
    private void saveContainerToSource(Player player) {
        if (this.broomEntity != null && !this.broomEntity.isRemoved()) {
            int size = this.broomEntity.getContainerSize();
            for (int i = 0; i < CONTAINER_SIZE && i < size; i++) {
                this.broomEntity.setContainerItem(i, this.container.getItem(i));
            }
        }
        if (this.broomItemStack != null && !this.broomItemStack.isEmpty()) {
            ItemStack[] items = new ItemStack[CONTAINER_SIZE];
            for (int i = 0; i < CONTAINER_SIZE; i++) {
                items[i] = this.container.getItem(i);
            }
            BroomItem.setBroomContainerItems(
                    player.level().registryAccess(), this.broomItemStack, items);
        }
    }

    // ==================== AbstractContainerMenu 重写 ====================

    /** Shift+点击 快速移动物品 */
    @Override
    public @NotNull ItemStack quickMoveStack(@NotNull Player player, int index) {
        ItemStack result = ItemStack.EMPTY;
        Slot slot = this.slots.get(index);
        if (slot != null && slot.hasItem()) {
            ItemStack stackInSlot = slot.getItem();
            result = stackInSlot.copy();

            // 槽位布局: 0 ~ CONTAINER_SIZE-1 = 容器槽位, 之后 = 玩家物品栏+快捷栏
            if (index < CONTAINER_SIZE) {
                // 容器 → 玩家物品栏
                if (!this.moveItemStackTo(stackInSlot, CONTAINER_SIZE, this.slots.size(), true)) {
                    return ItemStack.EMPTY;
                }
            } else {
                // 玩家物品栏 → 容器
                if (!this.moveItemStackTo(stackInSlot, 0, CONTAINER_SIZE, false)) {
                    return ItemStack.EMPTY;
                }
            }

            if (stackInSlot.isEmpty()) {
                slot.set(ItemStack.EMPTY);
            } else {
                slot.setChanged();
            }
        }
        return result;
    }

    @Override
    public boolean stillValid(@NotNull Player player) {
        if (this.broomEntity != null) {
            return !broomEntity.isRemoved();
        }
        if (this.broomItemStack != null) {
            return !broomItemStack.isEmpty();
        }
        return false;
    }

    @Override
    public void removed(@NotNull Player player) {
        super.removed(player);
        saveContainerToSource(player);
        this.container.stopOpen(player);
    }
}
