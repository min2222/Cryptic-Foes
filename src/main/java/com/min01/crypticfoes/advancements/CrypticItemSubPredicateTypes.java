package com.min01.crypticfoes.advancements;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.advancements.critereon.ItemStunCountPredicate;

import net.minecraft.advancements.critereon.ItemSubPredicate;
import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticItemSubPredicateTypes
{
	public static final DeferredRegister<ItemSubPredicate.Type<?>> ITEM_SUB_PREDICATE_TYPES = DeferredRegister.create(BuiltInRegistries.ITEM_SUB_PREDICATE_TYPE, CrypticFoes.MOD_ID);
	
	public static final Supplier<ItemSubPredicate.Type<ItemStunCountPredicate>> STUN_COUNT = ITEM_SUB_PREDICATE_TYPES.register("stun_count", () -> new ItemSubPredicate.Type<>(ItemStunCountPredicate.CODEC));
}
