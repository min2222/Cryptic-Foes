package com.min01.crypticfoes.event;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.advancements.CrypticCriteriaTriggers;
import com.min01.crypticfoes.api.entity.animatable.AbstractAnimatableMonster;
import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.attachments.CrypticAttachmentTypes;
import com.min01.crypticfoes.attachments.SilencingBlendHandler;
import com.min01.crypticfoes.block.CrypticBlocks;
import com.min01.crypticfoes.data.CrypticBlockTagsProvider;
import com.min01.crypticfoes.data.CrypticEntityTypeTagsProvider;
import com.min01.crypticfoes.data.CrypticItemTagsProvider;
import com.min01.crypticfoes.data.CrypticLootTableProvider;
import com.min01.crypticfoes.data.CrypticRecipeProvider;
import com.min01.crypticfoes.effect.CrypticMobEffects;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.entity.living.HowlerEntity;
import com.min01.crypticfoes.item.CrypticItems;
import com.min01.crypticfoes.network.UpdateModelPartPos;
import com.min01.crypticfoes.network.UpdateSilencingBlendPacket;
import com.min01.crypticfoes.particle.CrypticParticles;
import com.min01.crypticfoes.tags.CrypticItemTags;
import com.min01.crypticfoes.util.CrypticUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SpawnPlacementTypes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.TabVisibility;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.InstrumentItem;
import net.minecraft.world.item.Instruments;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.PlayLevelSoundEvent;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent;
import net.neoforged.neoforge.event.entity.RegisterSpawnPlacementsEvent.Operation;
import net.neoforged.neoforge.event.entity.living.EffectParticleModificationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingEntityUseItemEvent;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;
import net.neoforged.neoforge.event.level.ChunkWatchEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

@EventBusSubscriber(modid = CrypticFoes.MOD_ID)
public class EventHandler 
{
    @SubscribeEvent
    public static void onEntityAttributeCreation(EntityAttributeCreationEvent event) 
    {
    	event.put(CrypticEntities.HOWLER.get(), HowlerEntity.createAttributes().build());
    }
    
    @SubscribeEvent
    public static void onRegisterSpawnPlacements(RegisterSpawnPlacementsEvent event)
    {
    	event.register(CrypticEntities.HOWLER.get(), SpawnPlacementTypes.ON_GROUND, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, HowlerEntity::checkHowlerSpawnRules, Operation.AND);
    }
    
    @SubscribeEvent
    public static void onRegisterPayloadHandlers(RegisterPayloadHandlersEvent event)
    {
    	PayloadRegistrar registrar = event.registrar("1");
    	registrar.playToServer(UpdateModelPartPos.TYPE, UpdateModelPartPos.STREAM_CODEC, UpdateModelPartPos::handle);
    	registrar.playToClient(UpdateSilencingBlendPacket.TYPE, UpdateSilencingBlendPacket.STREAM_CODEC, UpdateSilencingBlendPacket::handle);
    }
    
    @SubscribeEvent
    public static void onGatherData(GatherDataEvent event)
    {
		DataGenerator generator = event.getGenerator();
		PackOutput output = generator.getPackOutput();
		CompletableFuture<HolderLookup.Provider> registries = event.getLookupProvider();
		ExistingFileHelper helper = event.getExistingFileHelper();
 
		boolean server = event.includeServer();
		
		//server;
		CrypticBlockTagsProvider blockTags = new CrypticBlockTagsProvider(output, registries, helper);
		generator.addProvider(server, blockTags);
		generator.addProvider(server, new CrypticItemTagsProvider(output, registries, blockTags.contentsGetter(), helper));
		generator.addProvider(server, new CrypticEntityTypeTagsProvider(output, registries, helper));
		generator.addProvider(server, new CrypticRecipeProvider(output, registries));
		generator.addProvider(server, new CrypticLootTableProvider(output, registries));
    }
    
    @SubscribeEvent
    public static void onBuildCreativeModeTabContents(BuildCreativeModeTabContentsEvent event) 
    {
    	ResourceKey<CreativeModeTab> tabKey = event.getTabKey();
    	if(tabKey == CreativeModeTabs.INGREDIENTS)
    	{
    		event.insertAfter(Items.STRING.getDefaultInstance(), CrypticItems.HOWLER_MEMBRANE.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    		event.insertAfter(Items.HONEYCOMB.getDefaultInstance(), CrypticItems.SILENCING_BLEND.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.FOOD_AND_DRINKS)
    	{
    		event.insertAfter(Items.RABBIT_STEW.getDefaultInstance(), CrypticItems.CAVE_SALAD.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.TOOLS_AND_UTILITIES)
    	{
    		event.insertAfter(InstrumentItem.create(Items.GOAT_HORN, BuiltInRegistries.INSTRUMENT.getHolderOrThrow(Instruments.DREAM_GOAT_HORN)), CrypticItems.MONSTROUS_HORN.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.COMBAT)
    	{
    		event.insertAfter(Items.DIAMOND_HORSE_ARMOR.getDefaultInstance(), CrypticItems.MONSTROUS_HORN.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.FUNCTIONAL_BLOCKS)
    	{
    		event.insertBefore(Items.PIGLIN_HEAD.getDefaultInstance(), CrypticItems.HOWLER_HEAD.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.SPAWN_EGGS)
    	{
    		event.insertAfter(Items.HORSE_SPAWN_EGG.getDefaultInstance(), CrypticItems.HOWLER_SPAWN_EGG.get().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    	if(tabKey == CreativeModeTabs.REDSTONE_BLOCKS)
    	{
    		event.insertAfter(Items.ARMOR_STAND.getDefaultInstance(), CrypticBlocks.SCREAMER.get().asItem().getDefaultInstance(), TabVisibility.PARENT_AND_SEARCH_TABS);
    	}
    }
    
	@SubscribeEvent
	public static void onPlayLevelSoundAtPosition(PlayLevelSoundEvent.AtPosition event)
	{
		Level level = event.getLevel();
		Holder<SoundEvent> holder = event.getSound();
		Vec3 pos = event.getPosition();
		BlockPos blockPos = BlockPos.containing(pos);
		BlockState blockState = level.getBlockState(blockPos);

		if(CrypticUtil.isSilenced(level, blockState.getBlock(), blockPos))
		{
			event.setCanceled(true);
			return;
		}
		
		if(holder != null);
		{
			SoundEvent sound = holder.value();
			if(sound == SoundEvents.BELL_BLOCK)
			{
				//this might be not good for performance;
				float size = 40.0F;
				List<HowlerEntity> list = level.getEntitiesOfClass(HowlerEntity.class, AABB.ofSize(pos, size, size, size), t -> t.isAnimationPlaying(3) && CommonUtil.distanceTo(t, pos) <= size);
				for(HowlerEntity howler : list)
				{
					howler.awake();
				}
			}
		}
	}
	
	@SubscribeEvent
	public static void onPlayLevelSoundAtEntity(PlayLevelSoundEvent.AtEntity event)
	{
		Level level = event.getLevel();
		Holder<SoundEvent> holder = event.getSound();
		Entity entity = event.getEntity();
		
		if(holder != null);
		{
			SoundEvent sound = holder.value();
			String name = sound.getLocation().toString();
			if(name.contains("goat_horn"))
			{
				//this might be not good for performance;
				float size = 40.0F;
				List<HowlerEntity> list = level.getEntitiesOfClass(HowlerEntity.class, AABB.ofSize(entity.position(), size, size, size), t -> t.isAnimationPlaying(3) && t.distanceTo(entity) <= size);
				for(HowlerEntity howler : list)
				{
					howler.awake();
				}
			}
		}
	}
    
    @SubscribeEvent
    public static void onEffectParticleModification(EffectParticleModificationEvent event)
    {
    	MobEffectInstance instance = event.getEffect();
    	Holder<MobEffect> effect = instance.getEffect();
    	if(effect.is(CrypticMobEffects.STUNNED.getKey()))
    	{
    		event.setParticleOptions(CrypticParticles.STUNNED.get());
    	}
    }
	
	@SubscribeEvent
	public static void onLevelTickPost(LevelTickEvent.Post event)
	{
		Level level = event.getLevel();
		SilencingBlendHandler handler = level.getData(CrypticAttachmentTypes.SILENCING_BLEND);
		handler.tick(level);
	}
	
    @SubscribeEvent
    public static void onChunkWatchSent(ChunkWatchEvent.Sent event)
    {
    	ServerLevel level = event.getLevel();
		SilencingBlendHandler handler = level.getData(CrypticAttachmentTypes.SILENCING_BLEND);
		handler.sync(level);
    }

	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event)
	{
		Player player = event.getEntity();
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		ItemStack stack = event.getItemStack();
		
		BlockState state = level.getBlockState(pos);
		Block block = state.getBlock();
		
		if(CrypticUtil.isSilenced(level, block, pos) && player instanceof ServerPlayer serverPlayer)
		{
			CrypticCriteriaTriggers.ITEM_USED_ON_SILENCED_BLOCK.get().trigger(serverPlayer, pos, stack);
		}
	}
	
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onLivingDeath(LivingDeathEvent event)
	{
		LivingEntity living = event.getEntity();
		DamageSource source = event.getSource();
		Entity entity = source.getEntity();
		if(entity instanceof ServerPlayer player && living instanceof AbstractAnimatableMonster)
		{
			//force award since vanilla advancements are hardcoded;
			CommonUtil.awardAdvancement(player, "minecraft:adventure/kill_a_mob");
		}
	}
	
	@SubscribeEvent
	public static void onLivingEntityFinishUseItem(LivingEntityUseItemEvent.Finish event)
	{
		LivingEntity entity = event.getEntity();
		ItemStack stack = event.getItem();
		if(stack.getFoodProperties(entity) != null && stack.is(CrypticItemTags.BURP_FOODS))
		{
			CrypticUtil.scream(entity);
		}
	}
	
	@SubscribeEvent
	public static void onLivingDamagePre(LivingDamageEvent.Pre event)
	{
		LivingEntity entity = event.getEntity();
		//remove effect when hurt;
		if(entity.hasEffect(CrypticMobEffects.STUNNED))
		{
			entity.removeEffect(CrypticMobEffects.STUNNED);
		}
	}
}
