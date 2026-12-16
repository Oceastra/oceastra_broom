package com.oceastra.oceastra_broom.datagen;

import com.oceastra.oceastra_broom.ModItems;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.world.item.Items;
import org.jetbrains.annotations.NotNull;

import java.util.concurrent.CompletableFuture;

public class ModRecipeProvider extends RecipeProvider {
    public ModRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
        super(output, registries);
    }

    @Override
    public void buildRecipes(@NotNull RecipeOutput recipeOutput) {
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BELL_ITEM.get(), 1)
                .pattern("A  ")
                .pattern(" BB")
                .pattern(" B ")
                .define('A', Items.IRON_INGOT)
                .define('B', Items.GOLD_INGOT)
                .unlockedBy("has_gold_ingot", has(Items.GOLD_INGOT))  // 解锁条件
                .save(recipeOutput);
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.BROOM_ITEM.get(), 1)
                .pattern("A  ")
                .pattern(" AB")
                .pattern(" CD")
                .define('A', Items.STICK)
                .define('B', Items.DIAMOND)
                .define('C', Items.PHANTOM_MEMBRANE)
                .define('D', Items.HAY_BLOCK)
                .unlockedBy("has_diamond", has(Items.DIAMOND))  // 解锁条件
                .save(recipeOutput);
        /*
        *         // 1. 有序配方示例（类似原版工作台合成，需要形状匹配）
        ShapedRecipeBuilder.shaped(RecipeCategory.MISC, ModItems.MY_CUSTOM_ITEM.get(), 1)
                .pattern("ABA")
                .pattern("BCB")
                .pattern("ABA")
                .define('A', Items.IRON_INGOT)
                .define('B', Items.GOLD_INGOT)
                .define('C', Items.DIAMOND)
                .unlockedBy("has_diamond", has(Items.DIAMOND))  // 解锁条件
                .save(recipeOutput);

        // 2. 无序配方示例（只需要材料数量对，位置随意）
        ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, ModItems.MY_CUSTOM_ITEM.get(), 1)
                .requires(Items.IRON_INGOT, 2)   // 需要2个铁锭
                .requires(Items.GOLD_INGOT, 1)
                .requires(Items.DIAMOND, 1)
                .unlockedBy("has_diamond", has(Items.DIAMOND))
                .save(recipeOutput, "yourmod_id:my_custom_item_shapeless"); // 自定义配方ID

        // 3. 烧炼配方（熔炉、高炉、烟熏炉通用）
        SimpleCookingRecipeBuilder.smelting(
                        Ingredient.of(ModItems.MY_CUSTOM_ITEM.get()),  // 输入
                        RecipeCategory.MISC,
                        ModItems.MY_CUSTOM_ITEM_SMELTED.get(),        // 输出物品（假设有）
                        0.35f,        // 经验值
                        200           // 烧制时间（单位是刻，200刻=10秒）
                )
                .unlockedBy("has_my_item", has(ModItems.MY_CUSTOM_ITEM.get()))
                .save(recipeOutput, "yourmod_id:my_item_smelting");
        * */
    }
}
