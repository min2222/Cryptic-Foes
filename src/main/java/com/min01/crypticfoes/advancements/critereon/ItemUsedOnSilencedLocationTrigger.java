package com.min01.crypticfoes.advancements.critereon;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger;

public class ItemUsedOnSilencedLocationTrigger extends ItemUsedOnLocationTrigger
{
	public ItemUsedOnSilencedLocationTrigger()
	{
		super(CrypticFoes.location("item_used_on_silenced_block"));
	}
}
