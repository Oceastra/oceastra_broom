package com.oceastra.oceastra_broom.gui;

import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

public class LockedSlot extends Slot {
    public LockedSlot(Container container, int slot, int x, int y) {
        super(container, slot, x, y);
    }
    @Override
    public boolean mayPickup(@NotNull Player player) {
        return false;   // 不能拿起
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        return false;   // 不能放入其他物品
    }

    @Override
    public boolean isActive() {
        return true;   // 可选：让槽位变灰不可见
    }
}
