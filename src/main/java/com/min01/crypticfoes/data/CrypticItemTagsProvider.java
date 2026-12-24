package com.min01.crypticfoes.data;

import java.util.concurrent.CompletableFuture;

import org.jetbrains.annotations.Nullable;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.item.CrypticItems;
import com.min01.crypticfoes.tags.CrypticItemTags;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.ItemTagsProvider;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class CrypticItemTagsProvider extends ItemTagsProvider
{
	public CrypticItemTagsProvider(PackOutput pOutput, CompletableFuture<Provider> pLookupProvider, CompletableFuture<TagLookup<Block>> pBlockTags, @Nullable ExistingFileHelper existingFileHelper)
	{
		super(pOutput, pLookupProvider, pBlockTags, CrypticFoes.MOD_ID, existingFileHelper);
	}

	@Override
	protected void addTags(Provider pProvider)
	{
		//cryptic foes;
		this.tag(CrypticItemTags.BURP_FOODS).add(CrypticItems.CAVE_SALAD.get());
		
		//forge;
		this.tag(ItemTags.SKULLS).add(CrypticItems.HOWLER_HEAD.get());
	}
}
