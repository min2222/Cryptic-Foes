package com.min01.crypticfoes.item;

import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.config.CrypticConfig;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BowlFoodItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;

public class CaveSaladItem extends BowlFoodItem
{
	public CaveSaladItem(Item.Properties pProperties)
	{
		super(pProperties);
	}
	
	@Override
	public ItemStack finishUsingItem(ItemStack pStack, Level pLevel, LivingEntity pLivingEntity)
	{
		if(pLivingEntity instanceof Player player)
		{
			if(!player.getAbilities().instabuild)
			{
				player.getCooldowns().addCooldown(pStack.getItem(), 20);
				//for farmers delight compat, otherwise it make entire stack to bowl;
				if(pStack.getCount() > 1)
				{
					pStack.shrink(1);
					player.getInventory().add(new ItemStack(Items.BOWL));
					return pStack;
				}
			}
		}
		return super.finishUsingItem(pStack, pLevel, pLivingEntity);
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