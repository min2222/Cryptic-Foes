package com.min01.crypticfoes.util;

import com.min01.crypticfoes.attachments.CrypticAttachmentTypes;
import com.min01.crypticfoes.attachments.SilencingBlendHandler;
import com.min01.crypticfoes.attachments.SilencingBlendHandler.SilencingBlendData;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.entity.projectile.HowlerScreamEntity;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;

public class CrypticUtil
{
	public static void scream(Entity owner)
	{
		scream(owner, 20, 0.0005F, 0.75F);
	}
	
	public static void scream(Entity owner, int stunDuration, float range, float velocity)
	{
		Level level = owner.level;
		HowlerScreamEntity scream = new HowlerScreamEntity(CrypticEntities.HOWLER_SCREAM.get(), level);
		scream.setOwner(owner);
		scream.setPos(owner.getEyePosition());
		scream.shootFromRotation(owner, owner.getXRot(), owner.getYRot(), 0.0F, velocity, 1.0F);
		scream.setStunDuration(stunDuration);
		scream.setRange(0.06F - range);
		level.addFreshEntity(scream);
	}
	
	public static void silenceBlock(Level level, Block block, BlockPos blockPos)
	{
		SilencingBlendHandler handler = level.getData(CrypticAttachmentTypes.SILENCING_BLEND);
		handler.addSilencingBlend(level, new SilencingBlendData(block, blockPos));
	}
	
	public static void unsilenceBlock(Level level, Block block, BlockPos blockPos)
	{
		SilencingBlendHandler handler = level.getData(CrypticAttachmentTypes.SILENCING_BLEND);
		handler.removeSilencingBlend(level, new SilencingBlendData(block, blockPos));
	}
	
	public static boolean isSilenced(Level level, Block block, BlockPos blockPos)
	{
		SilencingBlendHandler handler = level.getData(CrypticAttachmentTypes.SILENCING_BLEND);
		return handler.hasSilencingBlend(block, blockPos);
	}
}
