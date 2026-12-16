package com.oceastra.oceastra_broom.datagen;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, String modid, ExistingFileHelper exFileHelper) {
        super(output, modid, exFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        // 1. 生成一个最简单的方块模型
        // 这行代码会自动生成 blockstates/example_block.json 和 models/block/example_block.json
        //simpleBlock(ModMain.EXAMPLE_BLOCK.get());
        // 假设 ModBlocks.EXAMPLE_BLOCK 是你注册的方块

        // 2. 自动生成对应的物品模型
        // 这会让物品 example_block 直接使用方块的模型
        //simpleBlockItem(ModMain.EXAMPLE_BLOCK.get(), models().getExistingFile(modLoc("block/example_block")));
        // block/example_block 路径是基于 models/ 目录的
    }
}