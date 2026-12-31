package com.min01.crypticfoes.network;

import java.util.UUID;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.api.client.ModelPartPos;
import com.min01.crypticfoes.api.client.ModelPartPos.IModelPartPos;
import com.min01.crypticfoes.api.util.CommonUtil;

import io.netty.buffer.ByteBuf;
import net.minecraft.core.UUIDUtil;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public record UpdateModelPartPos(UUID entityUUID, String name, Vec3 pos) implements CustomPacketPayload
{
	public static final StreamCodec<ByteBuf, Vec3> VEC3_CODEC = StreamCodec.of(CommonUtil::writeVec3, CommonUtil::readVec3);
	
	public static final CustomPacketPayload.Type<UpdateModelPartPos> TYPE = new CustomPacketPayload.Type<>(CrypticFoes.location("update_model_part_pos"));
	public static final StreamCodec<ByteBuf, UpdateModelPartPos> STREAM_CODEC = StreamCodec.composite(UUIDUtil.STREAM_CODEC, UpdateModelPartPos::entityUUID, ByteBufCodecs.STRING_UTF8, UpdateModelPartPos::name, VEC3_CODEC, UpdateModelPartPos::pos, UpdateModelPartPos::new);

	public static void handle(UpdateModelPartPos message, IPayloadContext context)
	{
		context.enqueueWork(() ->
		{
			Player player = context.player();
			Entity entity = CommonUtil.getEntityByUUID(player.level, message.entityUUID);
			if(entity instanceof IModelPartPos partPos)
			{
				ModelPartPos modelPartPos = partPos.getModelPartPos();
				modelPartPos.setPos(message.name, message.pos);
			}
		});
	}

	@Override
	public Type<? extends CustomPacketPayload> type()
	{
		return TYPE;
	}
}
