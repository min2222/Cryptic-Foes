package com.min01.crypticfoes.entity.ai.goal;

import com.min01.crypticfoes.entity.living.HowlerEntity;

import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;

public class HowlerRandomLookAroundGoal extends RandomLookAroundGoal
{
	protected final HowlerEntity howler;
	
	public HowlerRandomLookAroundGoal(HowlerEntity howler)
	{
		super(howler);
		this.howler = howler;
	}
	
	@Override
	public boolean canUse()
	{
		//roar;
		if(this.howler.isAnimationPlaying(2))
		{
			return false;
		}
		return super.canUse();
	}
}
