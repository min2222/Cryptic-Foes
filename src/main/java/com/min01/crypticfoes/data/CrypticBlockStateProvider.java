package com.min01.crypticfoes.data;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.data.PackOutput;
import net.minecraftforge.client.model.generators.BlockStateProvider;
import net.minecraftforge.common.data.ExistingFileHelper;

public class CrypticBlockStateProvider extends BlockStateProvider
{
	public CrypticBlockStateProvider(PackOutput output, ExistingFileHelper exFileHelper)
	{
		super(output, CrypticFoes.MOD_ID, exFileHelper);
	}

	@Override
	protected void registerStatesAndModels()
	{
		
	}
}
