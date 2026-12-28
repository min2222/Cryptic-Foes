package com.min01.crypticfoes.capabilities;

import java.util.HashSet;
import java.util.Objects;
import java.util.Set;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.network.CrypticNetwork;
import com.min01.crypticfoes.network.UpdateSilencingBlendPacket;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.common.capabilities.AutoRegisterCapability;
import net.minecraftforge.common.util.INBTSerializable;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.registries.ForgeRegistries;

@AutoRegisterCapability
public class SilencingBlendCapability implements INBTSerializable<CompoundTag>
{
	public static final ResourceLocation ID = CrypticFoes.location("silencing_blend");
	
	private final Set<SilencingBlendData> data = new HashSet<>();
	private Level level;

	@Override
	public CompoundTag serializeNBT()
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
	public void deserializeNBT(CompoundTag nbt)
	{
		ListTag list = nbt.getList("SilencingBlendData", Tag.TAG_COMPOUND);
		for(int i = 0; i < list.size(); i++)
		{
			CompoundTag tag = list.getCompound(i);
			this.data.add(SilencingBlendData.read(tag));
		}
	}
	
	public void setLevel(Level level)
	{
		this.level = level;
	}
	
	public void tick()
	{
		this.data.removeIf(t -> t.remove(this.level));
	}
	
	public void addSilencingBlend(SilencingBlendData data)
	{
		if(this.data.add(data))
		{
			this.sendUpdatePacket(data, false);
		}
	}
	
	public void removeSilencingBlend(SilencingBlendData data)
	{
		if(this.data.removeIf(t -> t.equals(data)))
		{
			this.sendUpdatePacket(data, true);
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
	
	public void sync()
	{
		for(SilencingBlendData data : this.data)
		{
			this.sendUpdatePacket(data, false);
		}
	}
	
	private void sendUpdatePacket(SilencingBlendData data, boolean remove)
	{
		if(!this.level.isClientSide)
		{
			CrypticNetwork.CHANNEL.send(PacketDistributor.DIMENSION.with(() -> this.level.dimension()), new UpdateSilencingBlendPacket(this.level.dimension(), data, remove));
		}
	}
	
	public static record SilencingBlendData(Block block, BlockPos blockPos)
	{
		public CompoundTag write()
		{
			CompoundTag tag = new CompoundTag();
			tag.putString("Block", ForgeRegistries.BLOCKS.getKey(this.block).toString());
			tag.put("BlockPos", NbtUtils.writeBlockPos(this.blockPos));
			return tag;
		}
		
		public static SilencingBlendData read(CompoundTag tag)
		{
			return new SilencingBlendData(ForgeRegistries.BLOCKS.getValue(ResourceLocation.parse(tag.getString("Block"))), NbtUtils.readBlockPos(tag.getCompound("BlockPos")));
		}
		
		public static SilencingBlendData read(FriendlyByteBuf buf)
		{
			return new SilencingBlendData(ForgeRegistries.BLOCKS.getValue(buf.readResourceLocation()), buf.readBlockPos());
		}
		
		public void write(FriendlyByteBuf buf)
		{
			buf.writeResourceLocation(ForgeRegistries.BLOCKS.getKey(this.block));
			buf.writeBlockPos(this.blockPos);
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
