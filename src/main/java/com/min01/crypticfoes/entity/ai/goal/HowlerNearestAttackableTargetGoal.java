package com.min01.crypticfoes.entity.ai.goal;

import com.min01.crypticfoes.entity.living.HowlerEntity;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.phys.AABB;

public class HowlerNearestAttackableTargetGoal<T extends LivingEntity> extends NearestAttackableTargetGoal<T>
{
	protected final HowlerEntity howler;
	
	public HowlerNearestAttackableTargetGoal(HowlerEntity howler, Class<T> pTargetType, boolean pMustSee)
	{
		super(howler, pTargetType, pMustSee);
		this.howler = howler;
	}

	//copy of super method, use same method for player too;
	@Override
	protected void findTarget() 
	{
        this.target = this.mob.level.getNearestEntity(this.mob.level.getEntitiesOfClass(this.targetType, this.getTargetSearchArea(this.getFollowDistance()), (t) -> 
        {
            return true;
        }), this.targetConditions, this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
	}
	
	@Override
	protected AABB getTargetSearchArea(double pTargetDistance)
	{
		//return this.mob.getBoundingBox().inflate(15.0D, this.mob.level.getMaxBuildHeight(), 15.0D);
		return super.getTargetSearchArea(pTargetDistance);
	}
}
