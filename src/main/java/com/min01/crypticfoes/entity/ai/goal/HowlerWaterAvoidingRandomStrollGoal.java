package com.min01.crypticfoes.entity.ai.goal;

import com.min01.crypticfoes.entity.living.HowlerEntity;

import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;

public class HowlerWaterAvoidingRandomStrollGoal extends WaterAvoidingRandomStrollGoal
{
	protected final HowlerEntity howler;
	
	public HowlerWaterAvoidingRandomStrollGoal(HowlerEntity howler, double speedModifier)
	{
		super(howler, speedModifier);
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
