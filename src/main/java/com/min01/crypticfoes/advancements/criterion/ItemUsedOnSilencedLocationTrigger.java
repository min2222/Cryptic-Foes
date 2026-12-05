package com.min01.crypticfoes.advancements.criterion;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger;
import net.minecraft.resources.ResourceLocation;

public class ItemUsedOnSilencedLocationTrigger extends ItemUsedOnLocationTrigger
{
	public ItemUsedOnSilencedLocationTrigger()
	{
		super(ResourceLocation.fromNamespaceAndPath(CrypticFoes.MOD_ID, "item_used_on_silenced_block"));
	}
}