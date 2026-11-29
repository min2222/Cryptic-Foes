package com.min01.crypticfoes.api.entity;

import com.min01.crypticfoes.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;

import net.minecraft.world.entity.Mob;

public interface IAnimatable extends IMoveProperty
{
	default Mob mob()
	{
		return (Mob) this;
	}
	
	default void onAnimationTick()
    {
    	
    }
	
	default boolean onAnimationEnd(int state)
    {
    	return true;
    }
	
	default boolean isAnimationPlaying()
	{
		return this.getAnimationState() != 0 && this.getAnimationTick() > 0;
	}
	
	default boolean isAnimationPlaying(int state)
	{
		return this.getAnimationState() == state && this.isAnimationPlaying();
	}
	
	default boolean canUse()
	{
		return true;
	}
	
	default boolean canMove()
	{
		return true;
	}
	
	default boolean canLook()
	{
		return true;
	}
	
	void setAnimationState(int state);
	
	int getAnimationState();
	
	void setAnimationTick(int tick);
	
	int getAnimationTick();

	AnimationStateHolder getStateHolder();
	
	default MobClass getMobClass()
	{
		return MobClass.LAND;
	}
	
	@Override
	default MoveState getMoveState()
	{
		switch(this.getMobClass())
		{
		case LAND:
			return MoveState.WALK;
		case WATER:
			return MoveState.SWIM;
		case AIR:
			return MoveState.FLY;
		}
		return IMoveProperty.super.getMoveState();
	}

	//utility for get tick of animation length;
	default int convertToTick(float seconds)
	{
    	return (int) Math.ceil(seconds * 20);
	}
	
	default void moveToTarget()
	{
		this.mob().getNavigation().moveTo(this.mob().getTarget(), 1.0F);
	}

	default void lookAtTarget()
	{
		this.mob().lookAt(this.mob().getTarget(), 30.0F, 30.0F);
		this.mob().getLookControl().setLookAt(this.mob().getTarget(), 30.0F, 30.0F);
	}
	
	public static enum MobClass
	{
		LAND,
		WATER,
		AIR
	}
}
