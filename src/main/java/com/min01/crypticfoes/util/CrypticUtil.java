package com.min01.crypticfoes.util;

import com.min01.crypticfoes.capabilities.CrypticCapabilities;
import com.min01.crypticfoes.capabilities.SilencingBlendCapabilityImpl.SilencingBlendData;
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
		level.getCapability(CrypticCapabilities.SILENCING_BLEND).ifPresent(cap -> 
		{
			cap.addSilencingBlend(new SilencingBlendData(block, blockPos));
		});
	}
	
	public static void unsilenceBlock(Level level, Block block, BlockPos blockPos)
	{
		level.getCapability(CrypticCapabilities.SILENCING_BLEND).ifPresent(cap -> 
		{
			cap.removeSilencingBlend(new SilencingBlendData(block, blockPos));
		});
	}
	
	public static boolean isSilenced(Level level, Block block, BlockPos blockPos)
	{
		return level.getCapability(CrypticCapabilities.SILENCING_BLEND).map(t -> t.hasSilencingBlend(block, blockPos)).orElse(false);
	}
}
