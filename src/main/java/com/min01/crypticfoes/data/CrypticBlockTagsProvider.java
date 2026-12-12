package com.min01.crypticfoes.data;

import java.util.concurrent.CompletableFuture;

import org.jetbrains.annotations.Nullable;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.block.CrypticBlocks;
import com.min01.crypticfoes.tags.CrypticBlockTags;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraftforge.common.Tags;
import net.minecraftforge.common.data.BlockTagsProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

public class CrypticBlockTagsProvider extends BlockTagsProvider
{
	public CrypticBlockTagsProvider(PackOutput output, CompletableFuture<Provider> lookupProvider, @Nullable ExistingFileHelper existingFileHelper)
	{
		super(output, lookupProvider, CrypticFoes.MOD_ID, existingFileHelper);
	}

	@Override
	protected void addTags(Provider pProvider)
	{
		//cryptic foes;
		this.tag(CrypticBlockTags.BREAKABLE_BY_SCREAM).addTag(Tags.Blocks.GLASS_COLORLESS).addTag(Tags.Blocks.STAINED_GLASS).addTag(Tags.Blocks.GLASS_PANES).add(Blocks.POINTED_DRIPSTONE);
		
		//vanilla;
		this.tag(BlockTags.MINEABLE_WITH_PICKAXE).add(CrypticBlocks.SCREAMER.get(), CrypticBlocks.WEIGHT_BLOCK.get());
		this.tag(BlockTags.NEEDS_IRON_TOOL).add(CrypticBlocks.WEIGHT_BLOCK.get());
	}
}
