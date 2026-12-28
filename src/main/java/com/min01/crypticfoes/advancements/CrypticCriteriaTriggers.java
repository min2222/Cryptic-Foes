package com.min01.crypticfoes.advancements;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.advancements.CriteriaTriggers;
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger;

public class CrypticCriteriaTriggers
{
	public static final ItemUsedOnLocationTrigger ITEM_USED_ON_SILENCED_BLOCK = new ItemUsedOnLocationTrigger(CrypticFoes.location("item_used_on_silenced_block"));
	
	public static void init()
	{
		CriteriaTriggers.register(ITEM_USED_ON_SILENCED_BLOCK);
	}
}
