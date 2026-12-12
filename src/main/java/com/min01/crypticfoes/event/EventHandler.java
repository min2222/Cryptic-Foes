package com.min01.crypticfoes.event;

import java.util.concurrent.CompletableFuture;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.advancements.CrypticCriteriaTriggers;
import com.min01.crypticfoes.block.CrypticBlocks;
import com.min01.crypticfoes.data.CrypticBlockStateProvider;
import com.min01.crypticfoes.data.CrypticBlockTagsProvider;
import com.min01.crypticfoes.data.CrypticEntityTypeTagsProvider;
import com.min01.crypticfoes.data.CrypticItemModelProvider;
import com.min01.crypticfoes.data.CrypticItemTagsProvider;
import com.min01.crypticfoes.data.CrypticLootTableProvider;
import com.min01.crypticfoes.data.CrypticRecipeProvider;
import com.min01.crypticfoes.effect.CrypticEffects;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.entity.living.BumpyEntity;
import com.min01.crypticfoes.entity.living.HowlerEntity;
import com.min01.crypticfoes.item.CrypticItems;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.SpawnPlacements;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.Instruments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraftforge.common.data.ExistingFileHelper;
import net.minecraftforge.common.util.MutableHashedLinkedMap;
import net.minecraftforge.data.event.GatherDataEvent;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.event.entity.EntityAttributeCreationEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent;
import net.minecraftforge.event.entity.SpawnPlacementRegisterEvent.Operation;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLCommonSetupEvent;

@Mod.EventBusSubscriber(modid = CrypticFoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.MOD)
public class EventHandler 
{
	@SubscribeEvent
	public static void onFMLCommonSetup(FMLCommonSetupEvent event)
	{
		CrypticEffects.init();
		CrypticCriteriaTriggers.init();
	}
	
    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) 
    {
    	event.put(CrypticEntities.HOWLER.get(), HowlerEntity.createAttributes().build());
    	event.put(CrypticEntities.BUMPY.get(), BumpyEntity.createAttributes().build());
    }
    
    @SubscribeEvent
    public static void onSpawnPlacementRegister(SpawnPlacementRegisterEvent event)
    {
    	event.register(CrypticEntities.HOWLER.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, HowlerEntity::checkHowlerSpawnRules, Operation.AND);
    	event.register(CrypticEntities.BUMPY.get(), SpawnPlacements.Type.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, BumpyEntity::checkBumpySpawnRules, Operation.AND);
    }

    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event)
    {
		DataGenerator generator = event.getGenerator();
		PackOutput output = generator.getPackOutput();
		CompletableFuture<Provider> provider = event.getLookupProvider();
		ExistingFileHelper helper = event.getExistingFileHelper();
 
		boolean client = event.includeClient();
		boolean server = event.includeServer();
 
		//client;
		generator.addProvider(client, new CrypticBlockStateProvider(output, helper));
		generator.addProvider(client, new CrypticItemModelProvider(output, helper));
		
		//server;
		CrypticBlockTagsProvider blockTags = new CrypticBlockTagsProvider(output, provider, helper);
		generator.addProvider(server, blockTags);
		generator.addProvider(server, new CrypticItemTagsProvider(output, provider, blockTags.contentsGetter(), helper));
		generator.addProvider(server, new CrypticEntityTypeTagsProvider(output, provider, helper));
		generator.addProvider(server, new CrypticRecipeProvider(output));
		generator.addProvider(server, new CrypticLootTableProvider(output));
    }
    
    @SubscribeEvent
    public static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) 
    {
    	MutableHashedLinkedMap<ItemStack, CreativeModeTab.TabVisibility> entries = event.getEntries();
    	ResourceKey<CreativeModeTab> tabKey = event.getTabKey();
    	if(tabKey == CreativeModeTabs.INGREDIENTS)
    	{
    		entries.putAfter(Items.STRING.getDefaultInstance(), CrypticItems.HOWLER_MEMBRANE.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    		entries.putAfter(Items.HONEYCOMB.getDefaultInstance(), CrypticItems.SILENCING_BLEND.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.FOOD_AND_DRINKS)
    	{
    		entries.putAfter(Items.RABBIT_STEW.getDefaultInstance(), CrypticItems.CAVE_SALAD.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.TOOLS_AND_UTILITIES)
    	{
    		entries.putAfter(InstrumentItem.create(Items.GOAT_HORN, BuiltInRegistries.INSTRUMENT.getHolderOrThrow(Instruments.DREAM_GOAT_HORN)), CrypticItems.MONSTROUS_HORN.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.COMBAT)
    	{
    		entries.putAfter(Items.DIAMOND_HORSE_ARMOR.getDefaultInstance(), CrypticItems.MONSTROUS_HORN.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.FUNCTIONAL_BLOCKS)
    	{
    		entries.putBefore(Items.PIGLIN_HEAD.getDefaultInstance(), CrypticItems.HOWLER_HEAD.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.SPAWN_EGGS)
    	{
    		entries.putAfter(Items.HORSE_SPAWN_EGG.getDefaultInstance(), CrypticItems.HOWLER_SPAWN_EGG.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.REDSTONE_BLOCKS)
    	{
    		entries.putAfter(Items.ARMOR_STAND.getDefaultInstance(), CrypticBlocks.SCREAMER.get().asItem().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    }
}
