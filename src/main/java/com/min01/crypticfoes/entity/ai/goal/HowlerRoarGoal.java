package com.min01.crypticfoes.entity.ai.goal;

import java.util.EnumSet;

import com.min01.crypticfoes.api.ai.goal.AbstractAnimationGoal;
import com.min01.crypticfoes.api.client.ModelPartPos;
import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.entity.living.HowlerEntity;
import com.min01.crypticfoes.entity.projectile.HowlerScreamEntity;
import com.min01.crypticfoes.sound.CrypticSounds;

import net.minecraft.world.entity.ai.goal.Goal;

public class HowlerRoarGoal extends AbstractAnimationGoal<HowlerEntity>
{
	public HowlerRoarGoal(HowlerEntity mob)
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setAnimationState(2);
	}
	
	@Override
	public void tick() 
	{
		super.tick();
		if(this.getPassedTick() >= this.getDelay() && this.mob.getAnimationTick() >= 23) 
    	{
			ModelPartPos modelPartPos = this.mob.getModelPartPos();
			HowlerScreamEntity scream = new HowlerScreamEntity(CrypticEntities.HOWLER_SCREAM.get(), this.mob.level);
			scream.setOwner(this.mob);
			scream.setPos(modelPartPos.getPos("head"));
			scream.shootFromRotation(this.mob, this.mob.getXRot(), this.mob.getYHeadRot(), 0.0F, 0.8F, 1.0F);
			scream.setNoGravity(true);
			this.mob.level.addFreshEntity(scream);
    	}
	}
	
	@Override
	public void run() 
	{
		this.mob.playSound(CrypticSounds.HOWLER_SCREAM.get(), 4.0F, 1.0F);
	}
	
	@Override
	public int getDuration()
	{
		return CommonUtil.convertToTick(4.625F);
	}
	
	@Override
	public int getDelay() 
	{
		return CommonUtil.convertToTick(2.25F);
	}

	@Override
	public int getInterval() 
	{
		//13.35 sec, idk where is this from;
		return 267;
	}
}