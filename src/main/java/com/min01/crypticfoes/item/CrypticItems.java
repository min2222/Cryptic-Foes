package com.min01.crypticfoes.item;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.block.CrypticBlocks;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.item.component.CrypticDataComponentTypes;
import com.min01.crypticfoes.item.component.HornCharge;
import com.min01.crypticfoes.misc.CrypticFoods;

import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.level.block.Block;
import net.neoforged.neoforge.common.DeferredSpawnEggItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticItems
{
	public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, CrypticFoes.MOD_ID);
	
	public static final Supplier<Item> HOWLER_SPAWN_EGG = registerSpawnEgg("howler_spawn_egg", () -> CrypticEntities.HOWLER.get(), 5126973, 8214643);
	
	public static final Supplier<Item> HOWLER_MEMBRANE = ITEMS.register("howler_membrane", () -> new Item(new Item.Properties()));
	public static final Supplier<Item> MONSTROUS_HORN = ITEMS.register("monstrous_horn", () -> new MonstrousHornItem(new Item.Properties().stacksTo(1).component(CrypticDataComponentTypes.HORN_CHARGE, HornCharge.DEFAULT)));
	public static final Supplier<Item> SILENCING_BLEND = ITEMS.register("silencing_blend", () -> new SilencingBlendItem(new Item.Properties()));
	public static final Supplier<Item> CAVE_SALAD = ITEMS.register("cave_salad", () -> new CaveSaladItem(new Item.Properties().food(CrypticFoods.CAVE_SALAD).stacksTo(1)));
	
	public static final Supplier<Item> HOWLER_HEAD = ITEMS.register("howler_head", () -> new StandingAndWallBlockItem(CrypticBlocks.HOWLER_HEAD.get(), CrypticBlocks.HOWLER_WALL_HEAD.get(), new Item.Properties().rarity(Rarity.UNCOMMON), Direction.DOWN));
	public static final Supplier<Item> SCREAMER = ITEMS.register("screamer", () -> new ScreamerBlockItem(CrypticBlocks.SCREAMER.get(), new Item.Properties()));
	
	public static <T extends Block> Supplier<Item> registerBlockItem(String name, Supplier<T> block, Item.Properties properties)
	{
		return ITEMS.register(name, () -> new BlockItem(block.get(), properties));
	}
	
	public static Supplier<Item> registerSpawnEgg(String name, Supplier<EntityType<? extends Mob>> type, int color1, int color2)
	{
		return ITEMS.register(name, () -> new DeferredSpawnEggItem(type, color1, color2, new Item.Properties()));
	}
}
