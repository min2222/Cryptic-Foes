package com.min01.crypticfoes.item;

import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.config.CrypticConfig;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class CaveSaladItem extends Item
{
	public CaveSaladItem(Item.Properties properties)
	{
		super(properties);
	}
	
	@Override
	public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity livingEntity)
	{
		if(livingEntity instanceof Player player && !player.getAbilities().instabuild)
		{
			player.getCooldowns().addCooldown(stack.getItem(), 20);
		}
		return super.finishUsingItem(stack, level, livingEntity);
	}
	
	@Override
	public int getUseDuration(ItemStack stack, LivingEntity entity)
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