package com.oceastra.oceastra_broom.item;

import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.Style;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import java.util.List;

public class MarisaPendantItem extends Item {
    public MarisaPendantItem(Properties properties) {
        super(properties);
    }

    @Override
    public void appendHoverText(@NotNull ItemStack stack, @NotNull Item.TooltipContext context,
                                @NotNull List<Component> tooltipComponents, @NotNull TooltipFlag tooltipFlag) {
        tooltipComponents.add(Component.translatable("item.oceastra_broom.marisa_pendant.tooltip_1")
                .setStyle(Style.EMPTY.withItalic(true).withColor(0x808080)));
        tooltipComponents.add(Component.translatable("item.oceastra_broom.marisa_pendant.tooltip_2")
                .setStyle(Style.EMPTY.withItalic(true).withColor(0x808080)));
    }
}
