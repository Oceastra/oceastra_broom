package com.oceastra.oceastra_broom.gui;

import net.minecraft.tags.TagKey;
import net.minecraft.world.Container;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.NotNull;

import javax.annotation.Nullable;

/**
 * 限制槽位——只能放入匹配指定 {@link TagKey} 或指定 {@link Item} 的物品。
 * 两者都传入 null 时不做限制。
 */
public class UniqueSlot extends Slot {
    private final TagKey<Item> allowedTag;

    // 按标签过滤
    public UniqueSlot(Container container, int slot, int x, int y, @Nullable TagKey<Item> allowedTag) {
        super(container, slot, x, y);
        this.allowedTag = allowedTag;
    }

    @Override
    public int getMaxStackSize() {
        return 1;
    }

    @Override
    public boolean mayPlace(@NotNull ItemStack stack) {
        if (this.allowedTag != null) {
            return stack.is(this.allowedTag);
        }
        return true;
    }
}
