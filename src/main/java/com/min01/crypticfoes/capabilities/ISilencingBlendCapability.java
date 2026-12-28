package com.min01.crypticfoes.capabilities;

import java.util.Set;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.capabilities.SilencingBlendCapabilityImpl.SilencingBlendData;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;

@AutoRegisterCapability
public interface ISilencingBlendCapability extends INBTSerializable<CompoundTag>
{
	ResourceLocation ID = CrypticFoes.location("silencing_blend");

	void setLevel(Level level);
	
	void tick();
	
	void addSilencingBlend(SilencingBlendData data);
	
	void removeSilencingBlend(SilencingBlendData data);
	
	boolean hasSilencingBlend(Block block, BlockPos blockPos);
	
	Set<SilencingBlendData> getData();
}
