package com.min01.crypticfoes.enchantment;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.EnchantedBookItem;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentCategory;
import net.minecraft.world.item.enchantment.EnchantmentInstance;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class CrypticEnchantments 
{
	public static final DeferredRegister<Enchantment> ENCHANTMENTS = DeferredRegister.create(ForgeRegistries.ENCHANTMENTS, CrypticFoes.MOD_ID);
	
	public static void addAllEnchantments(CreativeModeTab.Output output, EnchantmentCategory category)
	{
		for(RegistryObject<Enchantment> object : ENCHANTMENTS.getEntries())
		{
			if(object.isPresent())
			{
				Enchantment enchantment = object.get();
				if(enchantment.category == category)
				{
					EnchantmentInstance instance = new EnchantmentInstance(enchantment, enchantment.getMaxLevel());
					output.accept(EnchantedBookItem.createForEnchantment(instance));
				}
			}
		}
	}
}
