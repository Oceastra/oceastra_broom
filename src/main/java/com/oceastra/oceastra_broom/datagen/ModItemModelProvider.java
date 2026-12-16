package com.oceastra.oceastra_broom.datagen;

import com.oceastra.oceastra_broom.ModItems;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, String modid, ExistingFileHelper existingFileHelper) {
        super(output, modid, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        // 为你的普通物品生成一个基本模型
        // 这会生成 models/item/example_item.json
        //withExistingParent(ModItems.BELL_ITEM.getId().getPath(), mcLoc("item/generated"))
                //.texture("layer0", modLoc("item/bell"));
        // 纹理文件应该放在 textures/item/example_item.png
    }
}