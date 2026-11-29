package com.min01.crypticfoes.api.entity;

public interface IMoveProperty
{
	//default value of RandomStrollGoal
	default int getRadiusX(MoveState state)
	{
		return 10;
	}

	//default value of RandomStrollGoal
	default int getRadiusY(MoveState state)
	{
		return 7;
	}

	//default value of RandomStrollGoal
	default int getInterval(MoveState state)
	{
		return 120;
	}
	
	default float getTurnX(MoveState state)
	{
		//default value of Dolphin
		if(state == MoveState.SWIM)
		{
			return 85.0F;
		}
		//default value of FlyingMoveControl;
		if(state == MoveState.FLY)
		{
			return 10.0F;
		}
		//default value of RandomStrollGoal
		return 0.0F;
	}

	default float getTurnY(MoveState state)
	{
		//default value of Dolphin
		if(state == MoveState.SWIM)
		{
			return 10.0F;
		}
		//default value of RandomStrollGoal
		return 90.0F;
	}
	
	default float getSpeedModifier(MoveState state)
	{
		if(!state.isGround())
		{
			return 0.1F;
		}
		return 1.0F;
	}
	
	//don't reset while flying or swimming;
	default boolean resetXRotOnTick()
	{
		return this.getMoveState() == MoveState.WALK;
	}

	default MoveState getMoveState()
	{
		return MoveState.WALK;
	}
	
	public static enum MoveState
	{
		WALK(true),
		SWIM(false),
		FLY(false);
		
		private final boolean isGround;
		
		private MoveState(boolean isGround)
		{
			this.isGround = isGround;
		}
		
		public boolean isGround()
		{
			return this.isGround;
		}
	}
}
