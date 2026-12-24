package com.min01.crypticfoes.item;

import com.min01.crypticfoes.item.component.CrypticDataComponentTypes;
import com.min01.crypticfoes.item.component.HornCharge;
import com.min01.crypticfoes.sound.CrypticSounds;
import com.min01.crypticfoes.util.Screamer;

import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;

public class MonstrousHornItem extends Item
{
	public MonstrousHornItem(Item.Properties pProperties)
	{
		super(pProperties);
	}
	
	@Override
	public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand pUsedHand)
	{
		ItemStack stack = player.getItemInHand(pUsedHand);
		HornCharge hornCharge = stack.get(CrypticDataComponentTypes.HORN_CHARGE);
		if(!hornCharge.isScreaming())
		{
			player.startUsingItem(pUsedHand);
			return InteractionResultHolder.consume(stack);
		}
		return InteractionResultHolder.pass(stack);
	}
	
	@Override
	public void onUseTick(Level level, LivingEntity livingEntity, ItemStack stack, int pRemainingUseDuration)
	{
		if(pRemainingUseDuration % 10 == 0)
		{
			HornCharge hornCharge = stack.get(CrypticDataComponentTypes.HORN_CHARGE);
			int charge = hornCharge.hornCharge();
			if(charge < 6)
			{
				stack.update(CrypticDataComponentTypes.HORN_CHARGE, HornCharge.DEFAULT, t -> t.setHornCharge(charge + 1));
				livingEntity.playSound(CrypticSounds.MONSTROUS_HORN_INHALE.get(), 1.0F, charge / 2.0F);
			}
		}
	}
	
	@Override
	public void inventoryTick(ItemStack stack, Level level, Entity pEntity, int pSlotId, boolean pIsSelected) 
	{
		HornCharge hornCharge = stack.get(CrypticDataComponentTypes.HORN_CHARGE);
		int charge = hornCharge.hornCharge();
		if(hornCharge.isScreaming())
		{
			int screamingTick = hornCharge.screamingTick();
			if(!pIsSelected || screamingTick >= charge * 6)
			{
				stack.update(CrypticDataComponentTypes.HORN_CHARGE, HornCharge.DEFAULT, t -> new HornCharge(false, 0, 0, 0));
				if(pEntity instanceof Player player)
				{
					player.getCooldowns().addCooldown(this, 140);
				}
			}
			else
			{
				stack.update(CrypticDataComponentTypes.HORN_CHARGE, HornCharge.DEFAULT, t -> t.setScreamingTick(screamingTick + 1));
				if(screamingTick % 2 == 0)
				{
					Screamer.scream(pEntity, charge * 20, charge * 0.0005F, 0.5F + (charge * 0.25F));
					if(level.random.nextFloat() <= 0.5F)
					{
						pEntity.playSound(CrypticSounds.MONSTROUS_HORN_SCREAM.get());
					}
				}
			}
		}
	}

	@Override
	public void releaseUsing(ItemStack stack, Level level, LivingEntity livingEntity, int timeCharged) 
	{
		HornCharge hornCharge = stack.get(CrypticDataComponentTypes.HORN_CHARGE);
		if(hornCharge.hornCharge() > 0)
		{
			stack.update(CrypticDataComponentTypes.HORN_CHARGE, HornCharge.DEFAULT, t -> t.setScreaming(true));
		}
	}
	
	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) 
	{
		return newStack.getItem() != this;
	}
	
	@Override
	public UseAnim getUseAnimation(ItemStack stack)
	{
		return UseAnim.TOOT_HORN;
	}
	
	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity)
	{
		return 72000;
	}
}