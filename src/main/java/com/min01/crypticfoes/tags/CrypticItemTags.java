package com.min01.crypticfoes.tags;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.tags.ItemTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

public class CrypticItemTags 
{
	public static final TagKey<Item> BURP_FOODS = create("burp_foods");
	
	public static TagKey<Item> create(String name) 
	{
		return ItemTags.create(CrypticFoes.location(name));
	}
}
