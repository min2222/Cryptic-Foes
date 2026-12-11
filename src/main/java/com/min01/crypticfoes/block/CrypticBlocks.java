package com.min01.crypticfoes.block;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.item.CrypticItems;
import com.min01.crypticfoes.misc.CrypticSkullTypes;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.minecraft.world.level.material.PushReaction;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class CrypticBlocks 
{
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(ForgeRegistries.BLOCKS, CrypticFoes.MOD_ID);
	
    public static final RegistryObject<Block> SCREAMER = registerBlockItem("screamer", () -> new ScreamerBlock());
    
    public static final RegistryObject<Block> SILENCING_BLEND_BLOCK = registerBlockItem("silencing_blend_block", () -> new Block(BlockBehaviour.Properties.copy(Blocks.HONEYCOMB_BLOCK)));
    public static final RegistryObject<Block> HOWLER_MEMBRANE_BLOCK = registerBlockItem("howler_membrane_block", () -> new Block(BlockBehaviour.Properties.copy(Blocks.HONEYCOMB_BLOCK)));
    
    public static final RegistryObject<Block> HOWLER_HEAD = BLOCKS.register("howler_head", () -> new CrypticSkullBlock(CrypticSkullTypes.HOWLER, BlockBehaviour.Properties.copy(Blocks.SKELETON_SKULL).instrument(NoteBlockInstrument.CUSTOM_HEAD)));
    public static final RegistryObject<Block> HOWLER_WALL_HEAD = BLOCKS.register("howler_wall_head", () -> new CrypticWallSkullBlock(CrypticSkullTypes.HOWLER, BlockBehaviour.Properties.copy(Blocks.SKELETON_WALL_SKULL).lootFrom(() -> HOWLER_HEAD.get())));
    
    public static final RegistryObject<Block> WEIGHT_BLOCK = registerBlockItem("weight_block", () -> new WeightBlock(BlockBehaviour.Properties.copy(Blocks.ANVIL).pushReaction(PushReaction.NORMAL).sound(SoundType.METAL)));

	public static <T extends Block> RegistryObject<T> registerBlockItem(String name, Supplier<T> block)
	{
		return registerBlockItem(name, block, new Item.Properties());
	}
	
	public static <T extends Block> RegistryObject<T> registerBlockItem(String name, Supplier<T> block, Item.Properties properties)
	{
		RegistryObject<T> object = BLOCKS.register(name, block);
		CrypticItems.registerBlockItem(name, object, properties);
		return object;
	}
}
