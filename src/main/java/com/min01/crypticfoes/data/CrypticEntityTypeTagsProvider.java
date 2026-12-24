package com.min01.crypticfoes.data;

import java.util.concurrent.CompletableFuture;

import org.jetbrains.annotations.Nullable;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.tags.CrypticEntityTypeTags;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.EntityTypeTagsProvider;
import net.minecraft.tags.EntityTypeTags;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class CrypticEntityTypeTagsProvider extends EntityTypeTagsProvider
{
	public CrypticEntityTypeTagsProvider(PackOutput pOutput, CompletableFuture<Provider> pProvider, @Nullable ExistingFileHelper existingFileHelper)
	{
		super(pOutput, pProvider, CrypticFoes.MOD_ID, existingFileHelper);
	}
	
	@Override
	protected void addTags(Provider pProvider)
	{
		//cryptic foes;
		this.tag(CrypticEntityTypeTags.RESIST_TO_STUN).add(CrypticEntities.HOWLER.get());
		
		//vanilla;
		this.tag(EntityTypeTags.FALL_DAMAGE_IMMUNE).add(CrypticEntities.HOWLER.get());
	}
}
