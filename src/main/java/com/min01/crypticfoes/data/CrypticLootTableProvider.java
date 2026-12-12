package com.min01.crypticfoes.data;

import java.util.Collections;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import com.google.common.collect.ImmutableList;
import com.min01.crypticfoes.block.CrypticBlocks;
import com.min01.crypticfoes.entity.CrypticEntities;

import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraftforge.registries.RegistryObject;

public class CrypticLootTableProvider extends LootTableProvider
{
	public CrypticLootTableProvider(PackOutput pOutput)
	{
		super(pOutput, Collections.emptySet(), ImmutableList.of(new LootTableProvider.SubProviderEntry(CrypticBlockLootSubProvider::new, LootContextParamSets.BLOCK), new LootTableProvider.SubProviderEntry(CrypticEntityLootSubProvider::new, LootContextParamSets.ENTITY)));
	}
	
	public static class CrypticEntityLootSubProvider extends EntityLootSubProvider
	{
		protected CrypticEntityLootSubProvider()
		{
			super(FeatureFlags.REGISTRY.allFlags());
		}

		@Override
		public void generate()
		{
			
		}
		
		@Override
		protected Stream<EntityType<?>> getKnownEntityTypes()
		{
			return CrypticEntities.ENTITY_TYPES.getEntries().stream().flatMap(RegistryObject::stream);
		}
	}

	public static class CrypticBlockLootSubProvider extends BlockLootSubProvider
	{
		protected CrypticBlockLootSubProvider()
		{
			super(Collections.emptySet(), FeatureFlags.REGISTRY.allFlags());
		}

		@Override
		protected void generate()
		{
			
		}

		@Override
		public Iterable<Block> getKnownBlocks()
		{
			return CrypticBlocks.BLOCKS.getEntries().stream().flatMap(RegistryObject::stream).collect(Collectors.toSet());
		}
	}
}