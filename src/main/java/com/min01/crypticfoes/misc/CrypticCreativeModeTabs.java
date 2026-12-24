package com.min01.crypticfoes.misc;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.block.CrypticBlocks;
import com.min01.crypticfoes.data.CrypticPaintingVariantTagsProvider;
import com.min01.crypticfoes.item.CrypticItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.NbtOps;
import net.minecraft.nbt.Tag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.decoration.Painting;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticCreativeModeTabs
{
	public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CrypticFoes.MOD_ID);

	public static final Supplier<CreativeModeTab> CRYPTIC_FOES = CREATIVE_MODE_TABS.register("crypticfoes", () -> CreativeModeTab.builder().title(Component.translatable("itemGroup.crypticfoes")).icon(() -> CrypticItems.HOWLER_MEMBRANE.get().getDefaultInstance()).displayItems((pParameters, pOutput) ->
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
	}).build());
	
	//copied from CreativeModeTabs;
	public static ItemStack createPainting(CreativeModeTab.ItemDisplayParameters parameters, ResourceKey<PaintingVariant> key)
	{
		HolderLookup.Provider holders = parameters.holders();
		HolderLookup.RegistryLookup<PaintingVariant> variants = holders.lookupOrThrow(Registries.PAINTING_VARIANT);
		
        RegistryOps<Tag> registryops = holders.createSerializationContext(NbtOps.INSTANCE);
        CustomData customData = CustomData.EMPTY.update(registryops, Painting.VARIANT_MAP_CODEC, variants.getOrThrow(key)).getOrThrow().update(t -> t.putString("id", "minecraft:painting"));
        ItemStack stack = new ItemStack(Items.PAINTING);
        stack.set(DataComponents.ENTITY_DATA, customData);
		return stack;
	}
}
