package com.min01.crypticfoes.api.entity;

import com.min01.crypticfoes.api.animation.AdvancedKeyframeAnimations.AnimationStateHolder;
import com.min01.crypticfoes.util.CrypticUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.fluids.FluidType;

public abstract class AbstractAnimatableCreature extends PathfinderMob implements IAnimatable
{
	private static final EntityDataAccessor<Integer> ANIMATION_STATE = SynchedEntityData.defineId(AbstractAnimatableCreature.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Integer> ANIMATION_TICK = SynchedEntityData.defineId(AbstractAnimatableCreature.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Boolean> HAS_VALID_TARGET = SynchedEntityData.defineId(AbstractAnimatableCreature.class, EntityDataSerializers.BOOLEAN);

	protected final AnimationStateHolder stateHolder = new AnimationStateHolder();
	
	public AbstractAnimatableCreature(EntityType<? extends PathfinderMob> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
	}
	
	@Override
	protected void defineSynchedData() 
	{
		super.defineSynchedData();
		this.entityData.define(ANIMATION_STATE, 0);
		this.entityData.define(ANIMATION_TICK, 0);
		this.entityData.define(HAS_VALID_TARGET, false);
	}
    
    @Override
    public void tick()
    {
    	super.tick();
    	
    	if(this.getAnimationTick() > 0)
    	{
    		this.setAnimationTick(this.getAnimationTick() - 1);
    	}
    	
    	if(this.getAnimationState() != 0 && this.getAnimationTick() <= 0)
		{
    		//return false to prevent state reset;
			if(this.onAnimationEnd(this.getAnimationState()))
			{
				this.setAnimationState(0);
			}
		}
    	
    	if(!this.level.isClientSide)
    	{
    		//only for check in client side, can't call getTarget with this;
    		this.setValidTarget(this.getTarget() != null &&  this.getTarget().isAlive());
    	}
    	else if(this.level.isClientSide)
    	{
    		this.onAnimationTick();
    	}
    }
    
	@Override
	public void baseTick() 
	{
		int i = this.getAirSupply();
		super.baseTick();
		if(this.getMobClass() == MobClass.WATER)
		{
			CrypticUtil.handleAirSupply(this, i);
		}
	}
	
	@Override
	public boolean canBreatheUnderwater() 
	{
		return this.getMobClass() == MobClass.WATER;
	}

	@Override
	public MobType getMobType()
	{
		return this.getMobClass() == MobClass.WATER ? MobType.WATER : super.getMobType();
	}

	@Override
	public boolean checkSpawnObstruction(LevelReader pLevel)
	{
		if(this.getMobClass() == MobClass.WATER)
		{
			return pLevel.isUnobstructed(this);
		}
		return super.checkSpawnObstruction(pLevel);
	}
	
	@Override
	protected void checkFallDamage(double pY, boolean pOnGround, BlockState pState, BlockPos pPos)
	{
		if(this.getMobClass() != MobClass.AIR)
		{
			super.checkFallDamage(pY, pOnGround, pState, pPos);
		}
	}
	
	@Override
	protected void playStepSound(BlockPos pPos, BlockState pState) 
	{
		if(this.getMoveState() != MoveState.SWIM)
		{
			super.playStepSound(pPos, pState);
		}
	}
    
    @Override
    public boolean isPushedByFluid(FluidType type)
    {
		if(this.getMobClass() == MobClass.WATER)
		{
			return false;
		}
    	return super.isPushedByFluid(type);
    }
    
	@Override
	public boolean onClimbable()
	{
		if(this.getMobClass() == MobClass.AIR)
		{
			return false;
		}
		return super.onClimbable();
	}
    
    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) 
    {
    	super.addAdditionalSaveData(pCompound);
    	pCompound.putInt("AnimationTick", this.getAnimationTick());
    	pCompound.putInt("AnimationState", this.getAnimationState());
    }
	
    @Override
    public void readAdditionalSaveData(CompoundTag pCompound) 
    {
    	super.readAdditionalSaveData(pCompound);
    	this.setAnimationTick(pCompound.getInt("AnimationTick"));
    	this.setAnimationState(pCompound.getInt("AnimationState"));
    }
    
    public void setValidTarget(boolean valid)
    {
    	this.entityData.set(HAS_VALID_TARGET, valid);
    }
    
    public boolean hasValidTarget()
    {
    	return this.entityData.get(HAS_VALID_TARGET);
    }

    @Override
	public void setAnimationState(int state)
	{
		this.entityData.set(ANIMATION_STATE, state);
	}
	
    @Override
	public int getAnimationState()
	{
		return this.entityData.get(ANIMATION_STATE);
	}
	
	@Override
	public void setAnimationTick(int tick) 
	{
		this.entityData.set(ANIMATION_TICK, tick);
	}
	
	@Override
	public int getAnimationTick() 
	{
		return this.entityData.get(ANIMATION_TICK);
	}
    
    @Override
    public AnimationStateHolder getStateHolder()
    {
    	return this.stateHolder;
    }
}