package com.min01.crypticfoes.item;

import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.config.CrypticConfig;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.entity.projectile.HowlerScreamEntity;
import com.min01.crypticfoes.misc.CrypticFoods;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class CaveSaladItem extends Item
{
	public CaveSaladItem() 
	{
		super(new Item.Properties().food(CrypticFoods.CAVE_SALAD).stacksTo(1));
	}
	
	@Override
	public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity)
	{
		ItemStack stack = super.finishUsingItem(pStack, pLevel, pLivingEntity);
		setCurrentHornCharge(pStack, 6);
		setScream(pStack, true);
		if(pLivingEntity instanceof Player player)
		{
			player.getCooldowns().addCooldown(pStack.getItem(), 20);
		}
		if(stack.getCount() > 1)
		{
			if(pLivingEntity instanceof Player player && !player.getAbilities().instabuild)
			{
				stack.shrink(1);
				player.getInventory().add(new ItemStack(Items.BOWL));
			}
			return stack;
		}
		return pLivingEntity instanceof Player player && player.getAbilities().instabuild ? stack : new ItemStack(Items.BOWL);
	}
	
	@Override
	public void inventoryTick(ItemStack pStack, Level pLevel, Entity pEntity, int pSlotId, boolean pIsSelected)
	{
		if(pIsSelected && isScream(pStack))
		{
			int charge = 6;
			int chargeTick = getHornChargeTick(pStack);
			int tick = getScreamTick(pStack);
			if(chargeTick < charge * 3)
			{
				setScreamTick(pStack, tick + 1);
				if(tick % 2 == 0)
				{
					HowlerScreamEntity scream = new HowlerScreamEntity(CrypticEntities.HOWLER_SCREAM.get(), pLevel);
					scream.setOwner(pEntity);
					scream.setPos(pEntity.getEyePosition());
					scream.shootFromRotation(pEntity, pEntity.getXRot(), pEntity.getYRot(), 0.0F, 0.5F + (charge * 0.25F), 1.0F);
					scream.setNoGravity(true);
					scream.setStunDuration(charge * 20);
					scream.setRange(0.06F - (charge * 0.0005F));
					pLevel.addFreshEntity(scream);
					setHornChargeTick(pStack, chargeTick + 1);
					pEntity.playSound(SoundEvents.PLAYER_BURP);
				}
			}
			else
			{
				reset(pStack, pEntity);
			}
		}
		else
		{
			reset(pStack, pEntity);
		}
	}
	
	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) 
	{
		return newStack.getItem() != this;
	}
	
    public static boolean isScream(ItemStack stack)
    {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getBoolean("isScream") : false;
    }

    public static void setScream(ItemStack stack, boolean scream)
    {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putBoolean("isScream", scream);
    }
	
	public static void reset(ItemStack stack, Entity entity)
	{
		setScream(stack, false);
		setScreamTick(stack, 0);
		setCurrentHornCharge(stack, 0);
		setHornChargeTick(stack, 0);
	}
	
    public static int getHornChargeTick(ItemStack stack)
    {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getInt("HornChargeTick") : 0;
    }

    public static void setHornChargeTick(ItemStack stack, int tick)
    {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("HornChargeTick", tick);
        if(tick % 3 == 0)
        {
        	setCurrentHornCharge(stack, getCurrentHornCharge(stack) - 1);
        }
    }
    
    public static int getCurrentHornCharge(ItemStack stack)
    {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getInt("CurrentHornCharge") : 0;
    }

    public static void setCurrentHornCharge(ItemStack stack, int charge)
    {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("CurrentHornCharge", charge);
    }
    
    public static int getScreamTick(ItemStack stack)
    {
        CompoundTag tag = stack.getTag();
        return tag != null ? tag.getInt("ScreamTick") : 0;
    }

    public static void setScreamTick(ItemStack stack, int tick)
    {
        CompoundTag tag = stack.getOrCreateTag();
        tag.putInt("ScreamTick", tick);
    }
	
	@Override
	public int getUseDuration(ItemStack pStack)
	{
		return 60;
	}
	
	@Override
	public int getMaxStackSize(ItemStack stack) 
	{
		if(CommonUtil.isModLoaded("farmersdelight") && CrypticConfig.enableFarmersDelightCompat.get())
		{
			return 16;
		}
		return super.getMaxStackSize(stack);
	}
}
