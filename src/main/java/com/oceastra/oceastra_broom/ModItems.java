package com.oceastra.oceastra_broom;

import com.oceastra.oceastra_broom.item.BellItem;
import com.oceastra.oceastra_broom.item.BroomItem;
import com.oceastra.oceastra_broom.item.MarisaPendantItem;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import static com.oceastra.oceastra_broom.ModMain.MODID;

public class ModItems {
        public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MODID);
        public static final DeferredItem<Item> BELL_ITEM = ITEMS.
            registerItem("bell", BellItem::new, new Item.Properties().food(new FoodProperties.Builder().alwaysEdible().nutrition(1).saturationModifier(2f).build()));
        public static final DeferredItem<BroomItem> BROOM_ITEM = ITEMS.
            registerItem("broom", BroomItem::new, new Item.Properties().stacksTo(1));
        public static final DeferredItem<MarisaPendantItem> MARISA_PENDANT_ITEM = ITEMS.
            registerItem("marisa_pendant", MarisaPendantItem::new, new Item.Properties().stacksTo(1));


        public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);
        public static final DeferredHolder<CreativeModeTab, CreativeModeTab> EXAMPLE_TAB = CREATIVE_MODE_TABS.register("oceastra_broom_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup.oceastra_broom")) //The language key for the title of your CreativeModeTab
            //.withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> BELL_ITEM.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(BELL_ITEM.get()); // Add the example item to the tab. For your own tabs, this method is preferred over the event
                output.accept(BROOM_ITEM.get());
                output.accept(MARISA_PENDANT_ITEM.get());
            }).build());
}
