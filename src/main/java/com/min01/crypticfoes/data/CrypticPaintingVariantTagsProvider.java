package com.min01.crypticfoes.data;

import java.util.concurrent.CompletableFuture;

import org.jetbrains.annotations.Nullable;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.PackOutput;
import net.minecraft.data.tags.PaintingVariantTagsProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.PaintingVariantTags;
import net.minecraft.world.entity.decoration.PaintingVariant;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

public class CrypticPaintingVariantTagsProvider extends PaintingVariantTagsProvider
{
    public static final ResourceKey<PaintingVariant> MOUNTAIN_HOLDER = ResourceKey.create(Registries.PAINTING_VARIANT, CrypticFoes.location("mountain_holder"));
    public static final ResourceKey<PaintingVariant> DWELLERS = ResourceKey.create(Registries.PAINTING_VARIANT, CrypticFoes.location("dwellers"));
    public static final ResourceKey<PaintingVariant> RESIN = ResourceKey.create(Registries.PAINTING_VARIANT, CrypticFoes.location("resin"));
    
	public CrypticPaintingVariantTagsProvider(PackOutput pOutput, CompletableFuture<Provider> pProvider, String modId, @Nullable ExistingFileHelper existingFileHelper)
	{
		super(pOutput, pProvider, CrypticFoes.MOD_ID, existingFileHelper);
	}

	@Override
	protected void addTags(Provider pProvider)
	{
		this.tag(PaintingVariantTags.PLACEABLE).add(MOUNTAIN_HOLDER, DWELLERS, RESIN);
	}
}
