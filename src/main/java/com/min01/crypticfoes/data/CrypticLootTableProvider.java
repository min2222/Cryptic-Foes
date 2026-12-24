package com.min01.crypticfoes.data;

import java.util.List;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.stream.Stream;

import com.min01.crypticfoes.block.CrypticBlocks;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.item.CrypticItems;

import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.data.loot.EntityLootSubProvider;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.EnchantedCountIncreaseFunction;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.parameters.LootContextParamSets;
import net.minecraft.world.level.storage.loot.predicates.LootItemKilledByPlayerCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;

public class CrypticLootTableProvider extends LootTableProvider
{
	public CrypticLootTableProvider(PackOutput output, CompletableFuture<HolderLookup.Provider> registries)
	{
		super(output, Set.of(), List.of(new LootTableProvider.SubProviderEntry(CrypticBlockLootSubProvider::new, LootContextParamSets.BLOCK), new LootTableProvider.SubProviderEntry(CrypticEntityLootSubProvider::new, LootContextParamSets.ENTITY)), registries);
	}
	
	public static class CrypticEntityLootSubProvider extends EntityLootSubProvider
	{
		protected CrypticEntityLootSubProvider(HolderLookup.Provider lookupProvider)
		{
			super(FeatureFlags.DEFAULT_FLAGS, lookupProvider);
		}

		@Override
		public void generate()
		{
			this.add(CrypticEntities.HOWLER.get(), LootTable.lootTable().withPool(LootPool.lootPool().setRolls(ConstantValue.exactly(1.0F)).add(LootItem.lootTableItem(CrypticItems.HOWLER_MEMBRANE.get()).apply(SetItemCountFunction.setCount(UniformGenerator.between(1.0F, 3.0F))).apply(EnchantedCountIncreaseFunction.lootingMultiplier(this.registries, UniformGenerator.between(0.0F, 1.0F)))).when(LootItemKilledByPlayerCondition.killedByPlayer())));
		}
		
		@Override
		protected Stream<EntityType<?>> getKnownEntityTypes()
		{
			return CrypticEntities.ENTITY_TYPES.getEntries().stream().map(t -> (EntityType<?>) t.value());
		}
	}

	public static class CrypticBlockLootSubProvider extends BlockLootSubProvider
	{
		protected CrypticBlockLootSubProvider(HolderLookup.Provider registries)
		{
			super(Set.of(), FeatureFlags.DEFAULT_FLAGS, registries);
		}

		@Override
		protected void generate()
		{
			this.dropSelf(CrypticBlocks.SILENCING_BLEND_BLOCK.get());
			this.dropSelf(CrypticBlocks.HOWLER_MEMBRANE_BLOCK.get());
			this.dropSelf(CrypticBlocks.SCREAMER.get());
			this.dropSelf(CrypticBlocks.HOWLER_HEAD.get());
		}

		@Override
		public Iterable<Block> getKnownBlocks()
		{
			return CrypticBlocks.BLOCKS.getEntries().stream().map(t -> (Block) t.value()).toList();
		}
	}
}