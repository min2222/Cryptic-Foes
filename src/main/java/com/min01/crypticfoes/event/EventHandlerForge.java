package com.min01.crypticfoes.event;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.api.entity.animatable.AbstractAnimatableMonster;
import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.effect.CrypticEffects;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.entity.projectile.HowlerScreamEntity;
import com.min01.crypticfoes.tags.CrypticItemTags;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.event.PlayLevelSoundEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingEntityUseItemEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CrypticFoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public class EventHandlerForge 
{
	@SubscribeEvent
	public static void onPlayLevelSoundAtPosition(PlayLevelSoundEvent.AtPosition event)
	{
		Holder<SoundEvent> sound = event.getSound();
		Level level = event.getLevel();
		BlockPos blockPos = BlockPos.containing(event.getPosition());
		//TODO silencing blend and howler awake;
	}
	
	@SubscribeEvent
	public static void onPlayLevelSoundAtEntity(PlayLevelSoundEvent.AtEntity event)
	{
		Holder<SoundEvent> sound = event.getSound();
		Level level = event.getLevel();
		BlockPos blockPos = event.getEntity().blockPosition();
		//TODO howler awake;
	}
	
	@SubscribeEvent(priority = EventPriority.LOWEST)
	public static void onLivingDeath(LivingDeathEvent event)
	{
		LivingEntity living = event.getEntity();
		DamageSource source = event.getSource();
		Entity entity = source.getEntity();
		if(entity instanceof ServerPlayer player && living instanceof AbstractAnimatableMonster)
		{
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
			HowlerScreamEntity scream = new HowlerScreamEntity(CrypticEntities.HOWLER_SCREAM.get(), pLevel);
			scream.setOwner(player);
			scream.setPos(player.getEyePosition());
			scream.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 0.75F, 1.0F);
			scream.setNoGravity(true);
			scream.setStunDuration(20);
			scream.setRange(0.06F - 0.0005F);
			pLevel.addFreshEntity(scream);
		}
	}
	
	@SubscribeEvent
	public static void onLivingDamage(LivingDamageEvent event)
	{
		LivingEntity entity = event.getEntity();
		if(entity.hasEffect(CrypticEffects.STUNNED.get()))
		{
			entity.removeEffect(CrypticEffects.STUNNED.get());
		}
	}
	
	@SubscribeEvent
	public static void onRightClickItem(PlayerInteractEvent.RightClickItem event)
	{
		LivingEntity entity = event.getEntity();
		if(entity.hasEffect(CrypticEffects.STUNNED.get()))
		{
			event.setCanceled(true);
		}
	}
	
	@SubscribeEvent
	public static void onRightClickBlock(PlayerInteractEvent.RightClickBlock event)
	{
		Player player = event.getEntity();
		Level level = event.getLevel();
		BlockPos pos = event.getPos();
		ItemStack stack = event.getItemStack();
		if(player.hasEffect(CrypticEffects.STUNNED.get()))
		{
			event.setCanceled(true);
		}
		//TODO silencing blend scrapping with axe;
	}
}