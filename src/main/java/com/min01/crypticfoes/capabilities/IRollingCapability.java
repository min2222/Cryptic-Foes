package com.min01.crypticfoes.capabilities;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.capabilities.ICapabilitySerializable;

@AutoRegisterCapability
public interface IRollingCapability extends ICapabilitySerializable<CompoundTag>
{
	ResourceLocation ID = CrypticFoes.location("rolling");

	void tick(LivingEntity entity);
}
