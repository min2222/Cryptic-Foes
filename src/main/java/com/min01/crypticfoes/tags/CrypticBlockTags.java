package com.min01.crypticfoes.tags;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.tags.BlockTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public class CrypticBlockTags 
{
	public static final TagKey<Block> BREAKABLE_BY_SCREAM = create("breakable_by_scream");
	
	public static TagKey<Block> create(String name) 
	{
		return BlockTags.create(CrypticFoes.location(name));
	}
}
