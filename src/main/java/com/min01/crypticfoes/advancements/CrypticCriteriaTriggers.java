package com.min01.crypticfoes.advancements;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.advancements.CriterionTrigger;
import net.minecraft.advancements.critereon.ItemUsedOnLocationTrigger;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticCriteriaTriggers
{
	public static final DeferredRegister<CriterionTrigger<?>> TRIGGER_TYPES = DeferredRegister.create(BuiltInRegistries.TRIGGER_TYPES, CrypticFoes.MOD_ID);
	
	public static final Supplier<ItemUsedOnLocationTrigger> ITEM_USED_ON_SILENCED_BLOCK = TRIGGER_TYPES.register("item_used_on_silenced_block", () -> new ItemUsedOnLocationTrigger());
}
