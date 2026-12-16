package com.oceastra.oceastra_broom;

import com.oceastra.oceastra_broom.gui.BroomMenu;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.function.Supplier;

public class ModMenus {
    public static final DeferredRegister<MenuType<?>> MENU_TYPES =
            DeferredRegister.create(BuiltInRegistries.MENU, ModMain.MODID);

    public static final Supplier<MenuType<BroomMenu>> BROOM_MENU = MENU_TYPES.register("broom_menu",
            () -> IMenuTypeExtension.create(BroomMenu::new));
}
