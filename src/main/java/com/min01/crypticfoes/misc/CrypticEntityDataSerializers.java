package com.min01.crypticfoes.misc;

import java.util.function.Supplier;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.api.util.CommonUtil;

import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.syncher.EntityDataSerializer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries;

public class CrypticEntityDataSerializers
{
	public static final DeferredRegister<EntityDataSerializer<?>> ENTITY_DATA_SERIALIZERS = DeferredRegister.create(NeoForgeRegistries.ENTITY_DATA_SERIALIZERS, CrypticFoes.MOD_ID);

	public static final StreamCodec<ByteBuf, Vec3> VEC3_CODEC = StreamCodec.of(CommonUtil::writeVec3, CommonUtil::readVec3);
	
	public static final Supplier<EntityDataSerializer<Vec3>> VEC3 = ENTITY_DATA_SERIALIZERS.register("vec3", () -> EntityDataSerializer.forValueType(VEC3_CODEC));
}