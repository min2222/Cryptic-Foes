package com.min01.crypticfoes.data;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.ItemModelProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

public class CrypticItemModelProvider extends ItemModelProvider
{
	public CrypticItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper)
	{
		super(output, CrypticFoes.MOD_ID, existingFileHelper);
	}

	@Override
	protected void registerModels()
	{
		
	}
}
