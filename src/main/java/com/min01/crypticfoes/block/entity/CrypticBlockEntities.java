package com.min01.crypticfoes.block.entity;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.block.CrypticBlocks;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticBlockEntities
{
    public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.BLOCK_ENTITY_TYPE, CrypticFoes.MOD_ID);
    
    public static final Supplier<BlockEntityType<CrypticSkullBlockEntity>> CRYPTIC_SKULL = BLOCK_ENTITY_TYPES.register("cryptic_skull", () -> BlockEntityType.Builder.of(CrypticSkullBlockEntity::new, CrypticBlocks.HOWLER_HEAD.get(), CrypticBlocks.HOWLER_WALL_HEAD.get()).build(null));
    public static final Supplier<BlockEntityType<ScreamerBlockEntity>> SCREAMER = BLOCK_ENTITY_TYPES.register("screamer", () -> BlockEntityType.Builder.of(ScreamerBlockEntity::new, CrypticBlocks.SCREAMER.get()).build(null));
}
