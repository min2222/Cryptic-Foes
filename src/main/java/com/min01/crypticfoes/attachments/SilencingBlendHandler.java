package com.min01.crypticfoes.attachments;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.min01.crypticfoes.network.UpdateSilencingBlendPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.common.util.INBTSerializable;
import net.neoforged.neoforge.network.PacketDistributor;

public class SilencingBlendHandler implements INBTSerializable<CompoundTag>
{
	private final Set<SilencingBlendData> data = new HashSet<>();

	@Override
	public CompoundTag serializeNBT(HolderLookup.Provider provider)
	{
		CompoundTag nbt = new CompoundTag();
		ListTag list = new ListTag();
		for(SilencingBlendData data : this.data)
		{
			list.add(data.write());
		}
		nbt.put("SilencingBlendData", list);
		return nbt;
	}

	@Override
	public void deserializeNBT(HolderLookup.Provider provider, CompoundTag nbt)
	{
		ListTag list = nbt.getList("SilencingBlendData", Tag.TAG_COMPOUND);
		for(int i = 0; i < list.size(); i++)
		{
			CompoundTag tag = list.getCompound(i);
			this.data.add(SilencingBlendData.read(tag));
		}
	}
	
	public void tick(Level level)
	{
		this.data.removeIf(t -> t.remove(level));
	}
	
	public void addSilencingBlend(Level level, SilencingBlendData data)
	{
		if(this.data.add(data))
		{
			this.sendUpdatePacket(level, data, false);
		}
	}
	
	public void removeSilencingBlend(Level level, SilencingBlendData data)
	{
		if(this.data.removeIf(t -> t.equals(data)))
		{
			this.sendUpdatePacket(level, data, true);
		}
	}
	
	public boolean hasSilencingBlend(Block block, BlockPos blockPos)
	{
		for(SilencingBlendData data : this.data)
		{
			if(data.block.equals(block) && data.blockPos.equals(blockPos))
			{
				return true;
			}
		}
		return false;
	}
	
	public Set<SilencingBlendData> getData()
	{
		return this.data;
	}
	
	public void sync(Level level)
	{
		for(SilencingBlendData data : this.data)
		{
			this.sendUpdatePacket(level, data, false);
		}
	}
	
	private void sendUpdatePacket(Level level, SilencingBlendData data, boolean remove)
	{
		if(level instanceof ServerLevel serverLevel)
		{
			PacketDistributor.sendToPlayersInDimension(serverLevel, new UpdateSilencingBlendPacket(level.dimension(), data, remove));
		}
	}
	
	public static record SilencingBlendData(Block block, BlockPos blockPos)
	{
		public static final StreamCodec<FriendlyByteBuf, SilencingBlendData> CODEC = StreamCodec.of(SilencingBlendData::write, SilencingBlendData::read);
		
		public CompoundTag write()
		{
			CompoundTag tag = new CompoundTag();
			tag.putString("Block", BuiltInRegistries.BLOCK.getKey(this.block).toString());
			tag.put("BlockPos", NbtUtils.writeBlockPos(this.blockPos));
			return tag;
		}
		
		public static SilencingBlendData read(CompoundTag tag)
		{
			return new SilencingBlendData(BuiltInRegistries.BLOCK.get(ResourceLocation.parse(tag.getString("Block"))), NbtUtils.readBlockPos(tag, "BlockPos").get());
		}
		
		public static SilencingBlendData read(FriendlyByteBuf buf)
		{
			return new SilencingBlendData(BuiltInRegistries.BLOCK.get(buf.readResourceLocation()), buf.readBlockPos());
		}
		
		public static void write(FriendlyByteBuf buf, SilencingBlendData data)
		{
			buf.writeResourceLocation(BuiltInRegistries.BLOCK.getKey(data.block));
			buf.writeBlockPos(data.blockPos);
		}
		
		public boolean remove(Level level)
		{
			BlockState blockState = level.getBlockState(this.blockPos);
			if(!blockState.is(this.block))
			{
				return true;
			}
			return false;
		}
		
		@Override
		public boolean equals(Object object)
		{
	    	if(this == object)
	    	{
	    		return true;
	    	}
	    	if(!(object instanceof SilencingBlendData data))
	    	{
	    		return false;
	    	}
			return this.block.equals(data.block) && this.blockPos.equals(data.blockPos);
		}
		
		@Override
		public int hashCode()
		{
			return Objects.hash(this.block, this.blockPos);
		}
	}
}
