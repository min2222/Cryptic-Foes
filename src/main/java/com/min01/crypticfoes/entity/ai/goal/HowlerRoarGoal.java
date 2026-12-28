package com.min01.crypticfoes.entity.ai.goal;

import java.util.EnumSet;

import com.min01.crypticfoes.api.ai.goal.AbstractAnimationGoal;
import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.entity.living.HowlerEntity;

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
	public int getDuration()
	{
		return CommonUtil.convertToTick(4.625F);
	}

	@Override
	public int getInterval() 
	{
		//13.35 sec, idk where is this from;
		return 267;
	}
}