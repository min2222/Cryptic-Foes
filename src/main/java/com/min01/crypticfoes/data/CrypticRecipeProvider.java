package com.min01.crypticfoes.data;

import java.util.concurrent.CompletableFuture;

import com.min01.crypticfoes.block.CrypticBlocks;
import com.min01.crypticfoes.item.CrypticItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.recipes.RecipeCategory;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.data.recipes.RecipeProvider;
import net.minecraft.data.recipes.ShapedRecipeBuilder;
import net.minecraft.data.recipes.ShapelessRecipeBuilder;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.Blocks;

public class CrypticRecipeProvider extends RecipeProvider
{
	public CrypticRecipeProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
	{
		super(output, registries);
	}

	@Override
	protected void buildRecipes(RecipeOutput output)
	{
		nineBlockStorageRecipes(output, RecipeCategory.MISC, CrypticItems.HOWLER_MEMBRANE.get(), RecipeCategory.BUILDING_BLOCKS, CrypticBlocks.HOWLER_MEMBRANE_BLOCK.get());
		nineBlockStorageRecipes(output, RecipeCategory.MISC, CrypticItems.SILENCING_BLEND.get(), RecipeCategory.BUILDING_BLOCKS, CrypticBlocks.SILENCING_BLEND_BLOCK.get());

		ShapedRecipeBuilder.shaped(RecipeCategory.COMBAT, CrypticItems.MONSTROUS_HORN.get()).define('H', CrypticItems.HOWLER_MEMBRANE.get()).define('I', Items.IRON_INGOT).define('G', Items.GOAT_HORN).pattern(" H ").pattern("IGH").pattern(" II").unlockedBy(getHasName(CrypticItems.HOWLER_MEMBRANE.get()), has(CrypticItems.HOWLER_MEMBRANE.get())).save(output);
		ShapedRecipeBuilder.shaped(RecipeCategory.REDSTONE, CrypticBlocks.SCREAMER.get()).define('H', CrypticItems.HOWLER_MEMBRANE.get()).define('D', Blocks.DEEPSLATE).define('R', Items.REDSTONE).define('I', Blocks.IRON_BLOCK).pattern("HDH").pattern("RIR").pattern("DDD").unlockedBy(getHasName(CrypticItems.HOWLER_MEMBRANE.get()), has(CrypticItems.HOWLER_MEMBRANE.get())).save(output);
		
		ShapelessRecipeBuilder.shapeless(RecipeCategory.MISC, CrypticItems.SILENCING_BLEND.get(), 4).requires(Items.HONEYCOMB).requires(CrypticItems.HOWLER_MEMBRANE.get()).unlockedBy(getHasName(CrypticItems.HOWLER_MEMBRANE.get()), has(CrypticItems.HOWLER_MEMBRANE.get())).save(output);
		ShapelessRecipeBuilder.shapeless(RecipeCategory.FOOD, CrypticItems.CAVE_SALAD.get()).requires(Items.BONE).requires(Items.BOWL).requires(CrypticItems.HOWLER_MEMBRANE.get()).requires(Items.ROTTEN_FLESH).unlockedBy(getHasName(CrypticItems.HOWLER_MEMBRANE.get()), has(CrypticItems.HOWLER_MEMBRANE.get())).save(output);
	}
}
