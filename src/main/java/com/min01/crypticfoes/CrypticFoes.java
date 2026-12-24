package com.min01.crypticfoes;

import com.min01.crypticfoes.block.CrypticBlocks;
import com.min01.crypticfoes.block.entity.CrypticBlockEntities;
import com.min01.crypticfoes.config.CrypticConfig;
import com.min01.crypticfoes.effect.CrypticMobEffects;
import com.min01.crypticfoes.enchantment.CrypticEnchantments;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.item.CrypticItems;
import com.min01.crypticfoes.misc.CrypticCreativeModeTabs;
import com.min01.crypticfoes.misc.CrypticEntityDataSerializers;
import com.min01.crypticfoes.misc.CrypticPaintingVariants;
import com.min01.crypticfoes.network.CrypticNetwork;
import com.min01.crypticfoes.particle.CrypticParticles;
import com.min01.crypticfoes.sound.CrypticSounds;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.config.ModConfig.Type;
import net.minecraftforge.fml.javafmlmod.FMLJavaModLoadingContext;

@Mod(CrypticFoes.MOD_ID)
public class CrypticFoes
{
	public static final String MOD_ID = "crypticfoes";
	
	public CrypticFoes(FMLJavaModLoadingContext ctx) 
	{
		IEventBus bus = ctx.getModEventBus();
		
		CrypticEntities.ENTITY_TYPES.register(bus);
		CrypticItems.ITEMS.register(bus);
		CrypticEntityDataSerializers.ENTITY_DATA_SERIALIZERS.register(bus);
		CrypticMobEffects.MOB_EFFECTS.register(bus);
		CrypticBlocks.BLOCKS.register(bus);
		CrypticBlockEntities.BLOCK_ENTITY_TYPES.register(bus);
		CrypticCreativeModeTabs.CREATIVE_MODE_TABS.register(bus);
		CrypticParticles.PARTICLES.register(bus);
		CrypticSounds.SOUNDS.register(bus);
		CrypticPaintingVariants.PAINTING_VARIANTS.register(bus);
		CrypticEnchantments.ENCHANTMENTS.register(bus);
		
		CrypticNetwork.registerMessages();
		ctx.registerConfig(Type.COMMON, CrypticConfig.CONFIG_SPEC, "crypticfoes.toml");
	}
	
	public static ResourceLocation location(String path)
	{
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
