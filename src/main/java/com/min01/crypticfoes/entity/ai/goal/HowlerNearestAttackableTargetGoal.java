package com.min01.crypticfoes.entity.ai.goal;

import com.min01.crypticfoes.entity.living.HowlerEntity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import net.minecraft.world.phys.AABB;

public class HowlerNearestAttackableTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T>
{
	protected final HowlerEntity howler;
	
	public HowlerNearestAttackableTargetGoal(HowlerEntity howler, Class<T> pTargetType, boolean pMustSee)
	{
		super(howler, pTargetType, pMustSee);
		this.howler = howler;
	}
	
	@Override
	public void start()
	{
		super.start();
		this.howler.awake();
	}

	//copy of super method, use getTargetSearchArea for player;
	@Override
	protected void findTarget() 
	{
		//use TargetingConditions.DEFAULT for bypass range();
        this.target = this.mob.level.getNearestEntity(this.mob.level.getEntitiesOfClass(this.targetType, this.getTargetSearchArea(this.getFollowDistance()), t -> true), TargetingConditions.DEFAULT, this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
	}
	
	@Override
	protected AABB getTargetSearchArea(double pTargetDistance)
	{
		//sleeping;
		if(this.howler.isAnimationPlaying(3))
		{
			return this.howler.getTargetSearchArea();
		}
		return super.getTargetSearchArea(pTargetDistance);
	}
}
