package com.min01.crypticfoes.advancements;

import com.min01.crypticfoes.advancements.critereon.ItemUsedOnSilencedLocationTrigger;

import net.minecraft.advancements.CriteriaTriggers;

public class CrypticCriteriaTriggers
{
	public static final ItemUsedOnSilencedLocationTrigger ITEM_USED_ON_SILENCED_BLOCK = new ItemUsedOnSilencedLocationTrigger();
	
	public static void init()
	{
		CriteriaTriggers.register(ITEM_USED_ON_SILENCED_BLOCK);
	}
}
