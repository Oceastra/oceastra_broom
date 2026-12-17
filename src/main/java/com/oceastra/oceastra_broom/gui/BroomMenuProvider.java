package com.oceastra.oceastra_broom.gui;

import com.oceastra.oceastra_broom.entity.BroomEntity;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

public class BroomMenuProvider implements MenuProvider {

    // 当这个Menu指向的是实体时，不需要锁定槽位，至少原版背包并不会有255号，如果要考虑兼容性，最好设置为-1然后传输int
    private int slotIndex = 255;
    private ItemStack broomItem = null;
    private BroomEntity broomEntity = null;

    public BroomMenuProvider(BroomEntity broomEntity) {
        this.broomEntity = broomEntity;
    }

    public BroomMenuProvider(ItemStack broomItem, int slotIndex) {
        this.broomItem = broomItem;
        this.slotIndex = slotIndex;
    }

    @Override
    public @NotNull Component getDisplayName() {
        return Component.translatable("gui.oceastra_broom.title");
    }

    @Nullable
    @Override
    public AbstractContainerMenu createMenu(int containerId, @NotNull Inventory playerInv, @NotNull Player player) {
        return new BroomMenu(containerId, playerInv, this.broomItem, this.broomEntity, this.slotIndex);
    }

    @Override
    public void writeClientSideData(@NotNull AbstractContainerMenu menu, @NotNull RegistryFriendlyByteBuf buf) {
        // 直接用服务端菜单加载好的模式，顺序要和客户端 Menu 构造函数对应着来
        BroomMenu broomMenu = (BroomMenu) menu;
        buf.writeByte(this.slotIndex); // 必须为第一个
        buf.writeByte(broomMenu.currentSitMode.ordinal());
        buf.writeByte(broomMenu.currentHoverMode.ordinal());
        buf.writeByte(broomMenu.currentEffectMode.ordinal());
    }
}
