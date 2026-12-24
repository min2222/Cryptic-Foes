package com.min01.crypticfoes.event;

import java.util.List;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.api.entity.animatable.AbstractAnimatableMonster;
import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.effect.CrypticMobEffects;
import com.min01.crypticfoes.entity.living.HowlerEntity;
import com.min01.crypticfoes.tags.CrypticItemTags;
import com.min01.crypticfoes.util.Screamer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CrypticFoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class EventHandlerForge 
{
	//TODO silencing blend
	@SubscribeEvent
	public static void onPlayLevelSoundAtPosition(PlayLevelSoundEvent.AtPosition event)
	{
		Level level = event.getLevel();
		Holder<SoundEvent> holder = event.getSound();
		Vec3 pos = event.getPosition();
		
		if(holder != null);
		{
			SoundEvent sound = holder.get();
			if(sound == SoundEvents.BELL_BLOCK)
			{
				//this might be not good for performance;
				float size = 40.0F;
				List<HowlerEntity> list = level.getEntitiesOfClass(HowlerEntity.class, AABB.ofSize(pos, size, size, size), t -> t.isAnimationPlaying(3) && CommonUtil.distanceTo(t, pos) <= 40.0F);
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
			SoundEvent sound = holder.get();
			String name = sound.getLocation().toString();
			if(name.contains("goat_horn"))
			{
				//this might be not good for performance;
				float size = 40.0F;
				List<HowlerEntity> list = level.getEntitiesOfClass(HowlerEntity.class, AABB.ofSize(entity.position(), size, size, size), t -> t.isAnimationPlaying(3) && t.distanceTo(entity) <= 40.0F);
				for(HowlerEntity howler : list)
				{
					howler.awake();
				}
			}
		}
	}

	//TODO silencing blend scrapping with axe;
	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event)
	{
		Player player = event.getEntity();
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		ItemStack stack = event.getItemStack();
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
		if(stack.isEdible() && stack.is(CrypticItemTags.BURP_FOODS))
		{
			Screamer.scream(entity);
		}
	}
	
	@SubscribeEvent
	public static void onLivingHurt(LivingHurtEvent event)
	{
		LivingEntity entity = event.getEntity();
		//remove effect when hurt;
		if(entity.hasEffect(CrypticMobEffects.STUNNED.get()))
		{
			entity.removeEffect(CrypticMobEffects.STUNNED.get());
		}
	}
}