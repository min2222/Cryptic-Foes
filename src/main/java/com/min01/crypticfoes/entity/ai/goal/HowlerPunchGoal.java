package com.min01.crypticfoes.entity.ai.goal;

import java.util.EnumSet;

import com.min01.crypticfoes.api.ai.goal.AbstractAnimationGoal;
import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.entity.living.HowlerEntity;
import com.min01.crypticfoes.sound.CrypticSounds;

import net.minecraft.world.entity.ai.goal.Goal;

public class HowlerPunchGoal extends AbstractAnimationGoal<HowlerEntity>
{
	public HowlerPunchGoal(HowlerEntity mob)
	{
		super(mob);
		this.setFlags(EnumSet.of(Goal.Flag.MOVE));
	}
	
	@Override
	public void start() 
	{
		super.start();
		this.mob.setAnimationState(1);
		this.mob.playSound(CrypticSounds.HOWLER_PUNCH.get(), 1.2F, 1.0F);
	}
	
	@Override
	public boolean canUse() 
	{
		return super.canUse() && this.mob.isWithinMeleeAttackRange(this.mob.getTarget());
	}
	
	@Override
	public void run() 
	{
		if(this.mob.getTarget() != null)
		{
			if(this.mob.isWithinMeleeAttackRange(this.mob.getTarget()))
			{
				this.mob.doHurtTarget(this.mob.getTarget());
			}
		}
	}

	@Override
	public int getDuration()
	{
		return CommonUtil.convertToTick(2.0F);
	}

	@Override
	public int getInterval() 
	{
		return 10;
	}
	
	@Override
	public int getDelay() 
	{
		return 24;
	}
}
