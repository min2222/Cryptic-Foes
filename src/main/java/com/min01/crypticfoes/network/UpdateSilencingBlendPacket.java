package com.min01.crypticfoes.network;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.attachments.CrypticAttachmentTypes;
import com.min01.crypticfoes.attachments.SilencingBlendHandler;
import com.min01.crypticfoes.attachments.SilencingBlendHandler.SilencingBlendData;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateSilencingBlendPacket(ResourceKey<Level> dimension, SilencingBlendData data, boolean remove) implements CustomPacketPayload
{
	public static final CustomPacketPayload.Type<UpdateSilencingBlendPacket> TYPE = new CustomPacketPayload.Type<>(CrypticFoes.location("update_silencing_blend"));
	public static final StreamCodec<FriendlyByteBuf, UpdateSilencingBlendPacket> STREAM_CODEC = StreamCodec.composite(ResourceKey.streamCodec(Registries.DIMENSION), UpdateSilencingBlendPacket::dimension, SilencingBlendData.CODEC, UpdateSilencingBlendPacket::data, ByteBufCodecs.BOOL, UpdateSilencingBlendPacket::remove, UpdateSilencingBlendPacket::new);

	public static void handle(UpdateSilencingBlendPacket message, IPayloadContext context)
	{
		context.enqueueWork(() ->
		{
			CommonUtil.getClientLevel(t ->
			{
				if(t.dimension().equals(message.dimension))
				{
					SilencingBlendHandler handler = t.getData(CrypticAttachmentTypes.SILENCING_BLEND);
					if(message.remove)
					{
						handler.removeSilencingBlend(t, message.data);
					}
					else
					{
						handler.addSilencingBlend(t, message.data);
					}
				}
			});
		});
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
