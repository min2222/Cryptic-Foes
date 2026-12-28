package com.min01.crypticfoes;

import com.min01.crypticfoes.advancements.CrypticCriteriaTriggers;
import com.min01.crypticfoes.advancements.CrypticItemSubPredicateTypes;
import com.min01.crypticfoes.attachments.CrypticAttachmentTypes;
import com.min01.crypticfoes.block.CrypticBlocks;
import com.min01.crypticfoes.block.entity.CrypticBlockEntities;
import com.min01.crypticfoes.config.CrypticConfig;
import com.min01.crypticfoes.effect.CrypticMobEffects;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.item.CrypticItems;
import com.min01.crypticfoes.item.component.CrypticDataComponentTypes;
import com.min01.crypticfoes.misc.CrypticCreativeModeTabs;
import com.min01.crypticfoes.particle.CrypticParticles;
import com.min01.crypticfoes.sound.CrypticSounds;

import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.javafmlmod.FMLModContainer;

@Mod(CrypticFoes.MOD_ID)
public class CrypticFoes
{
	public static final String MOD_ID = "crypticfoes";
	
	public CrypticFoes(FMLModContainer container, IEventBus bus) 
	{
		CrypticItems.ITEMS.register(bus);
		CrypticBlocks.BLOCKS.register(bus);
		CrypticBlockEntities.BLOCK_ENTITY_TYPES.register(bus);
		CrypticEntities.ENTITY_TYPES.register(bus);
		CrypticCreativeModeTabs.CREATIVE_MODE_TABS.register(bus);
		CrypticSounds.SOUNDS.register(bus);
		CrypticMobEffects.MOB_EFFECTS.register(bus);
		CrypticParticles.PARTICLES.register(bus);
		CrypticDataComponentTypes.DATA_COMPONENT_TYPES.register(bus);
		CrypticCriteriaTriggers.TRIGGER_TYPES.register(bus);
		CrypticItemSubPredicateTypes.ITEM_SUB_PREDICATE_TYPES.register(bus);
		CrypticAttachmentTypes.ATTACHMENT_TYPES.register(bus);
		
		container.registerConfig(Type.COMMON, CrypticConfig.CONFIG_SPEC, "crypticfoes.toml");
	}
	
	public static ResourceLocation location(String path)
	{
		return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
	}
}
