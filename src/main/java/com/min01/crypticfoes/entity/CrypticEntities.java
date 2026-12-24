package com.min01.crypticfoes.entity;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.api.entity.CameraShakeEntity;
import com.min01.crypticfoes.entity.living.HowlerEntity;
import com.min01.crypticfoes.entity.projectile.HowlerScreamEntity;

import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticEntities
{
	public static final DeferredRegister<EntityType<?>> ENTITY_TYPES = DeferredRegister.create(BuiltInRegistries.ENTITY_TYPE, CrypticFoes.MOD_ID);
	
	public static final Supplier<EntityType<CameraShakeEntity>> CAMERA_SHAKE = registerEntity("camera_shake", EntityType.Builder.<CameraShakeEntity>of(CameraShakeEntity::new, MobCategory.MISC).sized(0.0F, 0.0F));

	public static final Supplier<EntityType<HowlerEntity>> HOWLER = registerEntity("howler", createBuilder(HowlerEntity::new, MobCategory.MONSTER).sized(0.75F, 2.625F));
	public static final Supplier<EntityType<HowlerScreamEntity>> HOWLER_SCREAM = registerEntity("howler_scream", createBuilder(HowlerScreamEntity::new, MobCategory.MISC).sized(0.5F, 0.5F));

	public static <T extends Entity> EntityType.Builder<T> createBuilder(EntityType.EntityFactory<T> factory, MobCategory category)
	{
		return EntityType.Builder.<T>of(factory, category);
	}
	
	public static <T extends Entity> Supplier<EntityType<T>> registerEntity(String name, EntityType.Builder<T> builder) 
	{
		return ENTITY_TYPES.register(name, () -> builder.build(CrypticFoes.location(name).toString()));
	}
}
