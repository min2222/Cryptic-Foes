package com.min01.crypticfoes.block.entity;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.block.CrypticBlocks;

import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;

public class CrypticBlockEntities
{
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(ForgeRegistries.BLOCK_ENTITY_TYPES, CrypticFoes.MOD_ID);
    
    public static final RegistryObject<BlockEntityType<CrypticSkullBlockEntity>> CRYPTIC_SKULL = BLOCK_ENTITY_TYPES.register("cryptic_skull", () -> BlockEntityType.Builder.of(CrypticSkullBlockEntity::new, CrypticBlocks.HOWLER_HEAD.get(), CrypticBlocks.HOWLER_WALL_HEAD.get()).build(null));
    public static final RegistryObject<BlockEntityType<ScreamerBlockEntity>> SCREAMER = BLOCK_ENTITY_TYPES.register("screamer", () -> BlockEntityType.Builder.of(ScreamerBlockEntity::new, CrypticBlocks.SCREAMER.get()).build(null));
}
