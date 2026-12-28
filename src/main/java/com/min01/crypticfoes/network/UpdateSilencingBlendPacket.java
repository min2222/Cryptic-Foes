package com.min01.crypticfoes.network;

import java.util.function.Supplier;

import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.capabilities.CrypticCapabilities;
import com.min01.crypticfoes.capabilities.SilencingBlendCapabilityImpl.SilencingBlendData;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraftforge.network.NetworkEvent;

public class UpdateSilencingBlendPacket 
{
	private final ResourceKey<Level> dimension;
	private final SilencingBlendData data;
	private final boolean remove;

	public UpdateSilencingBlendPacket(ResourceKey<Level> dimension, SilencingBlendData data, boolean remove) 
	{
		this.dimension = dimension;
		this.data = data;
		this.remove = remove;
	}

	public static UpdateSilencingBlendPacket read(FriendlyByteBuf buf)
	{
		return new UpdateSilencingBlendPacket(buf.readResourceKey(Registries.DIMENSION), SilencingBlendData.read(buf), buf.readBoolean());
	}

	public void write(FriendlyByteBuf buf)
	{
		buf.writeResourceKey(this.dimension);
		this.data.write(buf);
		buf.writeBoolean(this.remove);
	}
	
	public static boolean handle(UpdateSilencingBlendPacket message, Supplier<NetworkEvent.Context> supplier) 
	{
		CommonUtil.handlePacket(supplier, ctx ->
		{
			CommonUtil.getClientLevel(t -> 
			{
				if(t.dimension().equals(message.dimension))
				{
					t.getCapability(CrypticCapabilities.SILENCING_BLEND).ifPresent(cap ->
					{
						if(message.remove)
						{
							cap.removeSilencingBlend(message.data);
						}
						else
						{
							cap.addSilencingBlend(message.data);
						}
					});
				}
			});
		});
		return true;
	}
}
