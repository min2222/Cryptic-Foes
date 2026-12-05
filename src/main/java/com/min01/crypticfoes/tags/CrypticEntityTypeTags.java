package com.min01.crypticfoes.tags;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.world.entity.EntityType;

public class CrypticEntityTypeTags 
{
	public static final TagKey<EntityType<?>> RESIST_TO_STUN = create("resist_to_stun");
	
	public static TagKey<EntityType<?>> create(String name) 
	{
		return TagKey.create(Registries.ENTITY_TYPE, CrypticFoes.location(name));
	}
}
