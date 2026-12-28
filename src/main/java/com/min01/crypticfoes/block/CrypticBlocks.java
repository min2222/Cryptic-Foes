package com.min01.crypticfoes.block;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.block.CrypticSkullBlock.CrypticSkullTypes;
import com.min01.crypticfoes.item.CrypticItems;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.properties.NoteBlockInstrument;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticBlocks 
{
	public static final DeferredRegister<Block> BLOCKS = DeferredRegister.create(BuiltInRegistries.BLOCK, CrypticFoes.MOD_ID);
	
    public static final Supplier<Block> SCREAMER = BLOCKS.register("screamer", () -> new ScreamerBlock(BlockBehaviour.Properties.ofFullCopy(Blocks.DEEPSLATE).requiresCorrectToolForDrops().noOcclusion()));
    
    public static final Supplier<Block> SILENCING_BLEND_BLOCK = registerBlockItem("silencing_blend_block", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.HONEYCOMB_BLOCK)));
    public static final Supplier<Block> HOWLER_MEMBRANE_BLOCK = registerBlockItem("howler_membrane_block", () -> new Block(BlockBehaviour.Properties.ofFullCopy(Blocks.HONEYCOMB_BLOCK)));
    
    public static final Supplier<Block> HOWLER_HEAD = BLOCKS.register("howler_head", () -> new CrypticSkullBlock(CrypticSkullTypes.HOWLER, BlockBehaviour.Properties.ofFullCopy(Blocks.SKELETON_SKULL).instrument(NoteBlockInstrument.CUSTOM_HEAD)));
    public static final Supplier<Block> HOWLER_WALL_HEAD = BLOCKS.register("howler_wall_head", () -> new CrypticWallSkullBlock(CrypticSkullTypes.HOWLER, BlockBehaviour.Properties.ofFullCopy(Blocks.SKELETON_WALL_SKULL).lootFrom(() -> HOWLER_HEAD.get())));
    
	public static <T extends Block> Supplier<T> registerBlockItem(String name, Supplier<T> block)
	{
		return registerBlockItem(name, block, new Item.Properties());
	}
	
	public static <T extends Block> Supplier<T> registerBlockItem(String name, Supplier<T> block, Item.Properties properties)
	{
		Supplier<T> object = BLOCKS.register(name, block);
		CrypticItems.ITEMS.register(name, () -> new BlockItem(object.get(), properties));
		return object;
	}
}
