package com.min01.crypticfoes.item;

import com.min01.crypticfoes.advancements.CrypticCriteriaTriggers;
import com.min01.crypticfoes.sound.CrypticSounds;
import com.min01.crypticfoes.util.Screamer;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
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
	public InteractionResultHolder<ItemStack> use(Level pLevel, Player pPlayer, InteractionHand pUsedHand)
	{
		ItemStack stack = pPlayer.getItemInHand(pUsedHand);
		if(!isScreaming(stack))
		{
			pPlayer.startUsingItem(pUsedHand);
			return InteractionResultHolder.consume(stack);
		}
		return InteractionResultHolder.pass(stack);
	}
	
	@Override
	public void onUseTick(Level pLevel, LivingEntity pLivingEntity, ItemStack pStack, int pRemainingUseDuration)
	{
		if(pRemainingUseDuration % 10 == 0)
		{
			int charge = getHornCharge(pStack);
			if(charge < 6)
			{
				setHornCharge(pStack, charge + 1);
				pLivingEntity.playSound(CrypticSounds.MONSTROUS_HORN_INHALE.get(), 1.0F, charge / 2.0F);
			}
		}
	}
	
	@Override
	public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected) 
	{
		int charge = getHornCharge(pStack);
		if(isScreaming(pStack))
		{
			int screamTick = getScreamTick(pStack);
			if(!pIsSelected || screamTick >= charge * 6)
			{
				setScreamTick(pStack, 0);
				setHornCharge(pStack, 0);
				setStunCount(pStack, 0);
				setScreaming(pStack, false);
				if(pEntity instanceof Player player)
				{
					player.getCooldowns().addCooldown(this, 140);
				}
			}
			else
			{
				setScreamTick(pStack, screamTick + 1);
				if(screamTick % 2 == 0)
				{
					Screamer.scream(pEntity, charge * 20, charge * 0.0005F, 0.5F + (charge * 0.25F));
					if(pLevel.random.nextFloat() <= 0.5F)
					{
						pEntity.playSound(CrypticSounds.MONSTROUS_HORN_SCREAM.get());
					}
				}
				if(getStunCount(pStack) >= 10 && pEntity instanceof ServerPlayer serverPlayer)
				{
					CrypticCriteriaTriggers.STUNNING_SPEECH.trigger(serverPlayer);
				}
			}
		}
	}

	@Override
	public void releaseUsing(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity, int pTimeCharged) 
	{
		int charge = getHornCharge(pStack);
		if(charge > 0)
		{
			setScreaming(pStack, true);
		}
	}
	
	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) 
	{
		return newStack.getItem() != this;
	}
	
	@Override
	public UseAnim getUseAnimation(ItemStack pStack)
	{
		return UseAnim.TOOT_HORN;
	}
	
	@Override
	public int getUseDuration(ItemStack pStack)
	{
		return 72000;
	}
	
    public static boolean isScreaming(ItemStack stack)
    {
        CompoundTag tag = stack.getOrCreateTag();
        return tag.getBoolean("isScreaming");
    }

    public static void setScreaming(ItemStack stack, boolean value)
    {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean("isScreaming", value);
    }
    
    public static int getStunCount(ItemStack stack)
    {
        CompoundTag tag = stack.getOrCreateTag();
        return tag.getInt("StunCount");
    }

    public static void setStunCount(ItemStack stack, int tick)
    {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("StunCount", tick);
    }
    
    public static int getScreamTick(ItemStack stack)
    {
        CompoundTag tag = stack.getOrCreateTag();
        return tag.getInt("ScreamTick");
    }

    public static void setScreamTick(ItemStack stack, int tick)
    {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("ScreamTick", tick);
    }
	
    public static int getHornCharge(ItemStack stack)
    {
        CompoundTag tag = stack.getOrCreateTag();
        return tag.getInt("HornCharge");
    }

    public static void setHornCharge(ItemStack stack, int charge)
    {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("HornCharge", charge);
    }
}