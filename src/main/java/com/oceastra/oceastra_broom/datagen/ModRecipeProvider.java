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
    }
}
