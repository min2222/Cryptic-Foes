package com.min01.crypticfoes.entity.ai.goal;

import com.min01.crypticfoes.api.misc.GroundPos;
import com.min01.crypticfoes.entity.living.HowlerEntity;

import net.minecraft.core.BlockPos;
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
        this.target = this.mob.level.getNearestEntity(this.mob.level.getEntitiesOfClass(this.targetType, this.getTargetSearchArea(this.getFollowDistance()), (t) -> 
        {
            return true;
        }), this.targetConditions, this.mob, this.mob.getX(), this.mob.getEyeY(), this.mob.getZ());
	}
	
	@Override
	protected AABB getTargetSearchArea(double pTargetDistance)
	{
		//sleeping;
		if(this.howler.isAnimationPlaying(3))
		{
			double size = 15.0D / 2.0D;
			BlockPos groundPos = GroundPos.getGroundPos(this.howler.level, this.howler.position());
			AABB aabb = new AABB(this.howler.getX() - size, groundPos.above().getY(), this.howler.getZ() - size, this.howler.getX() + size, this.howler.getSleepPos().getY(), this.howler.getZ() + size);
			return aabb;
		}
		return super.getTargetSearchArea(pTargetDistance);
	}
}
