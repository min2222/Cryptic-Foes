package com.min01.crypticfoes.misc;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.block.CrypticBlocks;
import com.min01.crypticfoes.data.CrypticPaintingVariantTagsProvider;
import com.min01.crypticfoes.enchantment.CrypticEnchantments;
import com.min01.crypticfoes.item.CrypticItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.RegistryObject;

public class CrypticCreativeModeTabs
{
	public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CrypticFoes.MOD_ID);

	public static final RegistryObject<CreativeModeTab> CRYPTIC_FOES = CREATIVE_MODE_TABS.register("crypticfoes", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.crypticfoes")).icon(() -> CrypticItems.HOWLER_MEMBRANE.get().getDefaultInstance()).displayItems((pParameters, pOutput) ->
	{
		pOutput.accept(CrypticItems.HOWLER_SPAWN_EGG.get());
		pOutput.accept(CrypticItems.HOWLER_MEMBRANE.get());
		pOutput.accept(CrypticBlocks.HOWLER_MEMBRANE_BLOCK.get());
		pOutput.accept(CrypticItems.SILENCING_BLEND.get());
		pOutput.accept(CrypticBlocks.SILENCING_BLEND_BLOCK.get());
		pOutput.accept(CrypticItems.CAVE_SALAD.get());
		pOutput.accept(CrypticItems.MONSTROUS_HORN.get());
		pOutput.accept(CrypticBlocks.SCREAMER.get());
		pOutput.accept(CrypticItems.HOWLER_HEAD.get());
		pOutput.accept(createPainting(pParameters, CrypticPaintingVariantTagsProvider.RESIN));
		pOutput.accept(createPainting(pParameters, CrypticPaintingVariantTagsProvider.DWELLERS));
		pOutput.accept(createPainting(pParameters, CrypticPaintingVariantTagsProvider.MOUNTAIN_HOLDER));
		pOutput.accept(CrypticItems.BUMPY_SPAWN_EGG.get());
		pOutput.accept(CrypticItems.STURDY_SHELL.get());
		pOutput.accept(CrypticItems.ROLLING_CHESTPLATE.get());
		pOutput.accept(CrypticItems.ROLLING_UPGRADE_SMITHING_TEMPLATE.get());
		pOutput.accept(CrypticBlocks.WEIGHT_BLOCK.get());
		pOutput.accept(CrypticItems.BALL.get());
		CrypticEnchantments.addAllEnchantments(pOutput, CrypticEnchantments.ROLLING_CHESTPLATE);
	}).build());
	
	//copied from CreativeModeTabs;
	public static ItemStack createPainting(CreativeModeTab.ItemDisplayParameters parameters, ResourceKey<PaintingVariant> key)
	{
		HolderLookup.Provider holders = parameters.holders();
		HolderLookup.RegistryLookup<PaintingVariant> variants = holders.lookupOrThrow(Registries.PAINTING_VARIANT);
		ItemStack stack = Items.PAINTING.getDefaultInstance();
		CompoundTag tag = stack.getOrCreateTagElement("EntityTag");
		Painting.storeVariant(tag, variants.getOrThrow(key));
		return stack;
	}
}
