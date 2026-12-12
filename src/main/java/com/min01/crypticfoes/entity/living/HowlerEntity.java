package com.min01.crypticfoes.entity.living;

import com.min01.crypticfoes.api.ai.goal.LookAtTargetGoal;
import com.min01.crypticfoes.api.ai.goal.MoveToTargetGoal;
import com.min01.crypticfoes.api.animation.AdvancedAnimationState;
import com.min01.crypticfoes.api.entity.animatable.AbstractAnimatableMonster;
import com.min01.crypticfoes.api.misc.GroundPos;
import com.min01.crypticfoes.api.util.AnimalUtil;
import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.entity.ai.goal.HowlerNearestAttackableTargetGoal;
import com.min01.crypticfoes.entity.ai.goal.HowlerPunchGoal;
import com.min01.crypticfoes.entity.ai.goal.HowlerRoarGoal;
import com.min01.crypticfoes.item.CrypticItems;
import com.min01.crypticfoes.sound.CrypticSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;

public class HowlerEntity extends AbstractAnimatableMonster
{
	private static final EntityDataAccessor<BlockPos> SLEEP_POS = SynchedEntityData.defineId(HowlerEntity.class, EntityDataSerializers.BLOCK_POS);

	public final AdvancedAnimationState idleAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState walkAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState punchAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState roarAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState sleepAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState awakeAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState fallAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState landAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState flyStartAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState flyAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState flyEndAnimationState = new AdvancedAnimationState(this);
	public final AnimationState blinkAnimationState = new AnimationState();

	//transient data;
	private int ambientTick;
	private int targetTick;
	
	public HowlerEntity(EntityType<? extends Monster> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
	}
	
    public static AttributeSupplier.Builder createAttributes()
    {
        return Monster.createMonsterAttributes()
    			.add(Attributes.MAX_HEALTH, 40.0F)
    			.add(Attributes.ARMOR, 10.0F)
    			.add(Attributes.ATTACK_DAMAGE, 10.0F)
    			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0F)
    			.add(Attributes.MOVEMENT_SPEED, 0.35F)
    			.add(Attributes.FOLLOW_RANGE, 25.0F);
    }
    
    @Override
    protected void registerGoals() 
    {
    	this.goalSelector.addGoal(10, new RandomLookAroundGoal(this));
    	this.goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, 0.5F));
        this.goalSelector.addGoal(1, new MoveToTargetGoal<>(this));
        this.goalSelector.addGoal(1, new LookAtTargetGoal<>(this));
        this.goalSelector.addGoal(0, new HowlerPunchGoal(this));
        this.goalSelector.addGoal(0, new HowlerRoarGoal(this));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new HowlerNearestAttackableTargetGoal<>(this, Player.class, true));
    }
    
    @Override
    protected void defineSynchedData()
    {
    	super.defineSynchedData();
    	this.entityData.define(SLEEP_POS, BlockPos.ZERO);
    }

    @Override
    protected void customServerAiStep()
    {
		//target is invalid;
		if(this.getTarget() == null || !this.getTarget().isAlive())
		{
    		if(this.targetTick++ >= 10)
    		{
    			this.targetTick = 0;
    			if(!this.level.canSeeSky(this.blockPosition()) && this.onGround() && !this.isAnimationPlaying())
    			{
    	   			BlockPos ceilingPos = GroundPos.getCeilingPos(this.level, this.getX(), this.getY(), this.getZ()).below();
        			if(!this.level.canSeeSky(ceilingPos) && CommonUtil.verticalDistanceTo(this.getY(), ceilingPos.getY()) >= 8.0F)
        			{
            			this.setSleepPos(ceilingPos);
            			
            			//fly start;
            			this.setAnimationState(7);
            			this.setAnimationTick(this.convertToTick(2.2917F));
            			
            			this.getNavigation().stop();
                		this.playSound(CrypticSounds.HOWLER_FLY_START.get());
        			}
    			}
    		}
    		
    		//flying;
    		if(this.isAnimationPlaying(8))
    		{
    			this.addDeltaMovement(new Vec3(0.0F, 0.05F, 0.0F));
    			if(this.tickCount % 20 == 0)
    			{
            		this.playSound(CrypticSounds.HOWLER_FLY.get());
    			}

    			//collision above;
    			if(this.verticalCollision && !this.verticalCollisionBelow)
    			{
        			//fly end;
    				this.setAnimationState(9);
    				this.setAnimationTick(this.convertToTick(1.75F));
    			}
    		}
		}
		//falling;
		else if(this.isAnimationPlaying(5))
		{
			if(this.onGround())
			{
				//land;
				this.setAnimationState(6);
				this.setAnimationTick(this.convertToTick(2.125F));
				
				//mace particle, copied from 1.21.1
				if(this.level instanceof ServerLevel serverLevel)
				{
					//same with getOnPosLegacy;
					BlockPos blockPos = this.getOnPos(0.2F);
		            Vec3 vec3 = blockPos.getCenter().add(0.0F, 0.5F, 0.0F);
					BlockState blockState = this.level.getBlockState(blockPos);
					
		            serverLevel.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, blockState), vec3.x, vec3.y, vec3.z, 50, 0.3F, 0.3F, 0.3F, 0.15F);
				}
			}
		}
    }
    
    @Override
    public void onAnimationTick()
    {
    	float threshold = 1.0E-1F;
		this.idleAnimationState.animateWhen(!this.isAnimationPlaying() && !CommonUtil.isMoving(this, threshold), this.tickCount);
		this.walkAnimationState.animateWhen(!this.isAnimationPlaying() && CommonUtil.isMoving(this, threshold), this.tickCount);
		this.punchAnimationState.animateWhen(this.isAnimationPlaying(1), this.tickCount);
		this.roarAnimationState.animateWhen(this.isAnimationPlaying(2), this.tickCount);
		this.sleepAnimationState.animateWhen(this.isAnimationPlaying(3), this.tickCount);
		this.awakeAnimationState.animateWhen(this.isAnimationPlaying(4), this.tickCount);
		this.fallAnimationState.animateWhen(this.isAnimationPlaying(5), this.tickCount);
		this.landAnimationState.animateWhen(this.isAnimationPlaying(6), this.tickCount);
		this.flyStartAnimationState.animateWhen(this.isAnimationPlaying(7), this.tickCount);
		this.flyAnimationState.animateWhen(this.isAnimationPlaying(8), this.tickCount);
		this.flyEndAnimationState.animateWhen(this.isAnimationPlaying(9), this.tickCount);

		if(this.isAlive())
		{
			if(this.random.nextInt(1000) < this.ambientTick++)
			{
				this.ambientTick = this.getAmbientSoundInterval();
				//stop before start;
	    		this.blinkAnimationState.stop();
				this.blinkAnimationState.startIfStopped(this.tickCount);
			}
		}
    }
    
    @Override
    public boolean onAnimationEnd(int state)
    {
    	//fly start;
    	if(state == 7)
    	{
    		this.setAnimationState(8);
    		return false;
    	}
    	//fly end;
    	if(state == 9)
    	{
    		//sleeping;
    		this.setAnimationState(3);
    		return false;
    	}
    	//awake;
    	if(state == 4)
    	{
    		//falling;
    		this.setAnimationState(5);
    		return false;
    	}
    	//prevent reset for sleeping, falling, flying;
    	if(state == 3 || state == 5 || state == 8)
    	{
    		return false;
    	}
    	return super.onAnimationEnd(state);
    }
    
    @Override
    public boolean isAnimationPlaying()
    {
    	//ignore tick check for sleeping, falling, flying;
    	if(this.getAnimationState() == 3 || this.getAnimationState() == 5 || this.getAnimationState() == 8)
    	{
    		return true;
    	}
    	return super.isAnimationPlaying();
    }
    
    @Override
    public void travel(Vec3 pTravelVector)
    {
    	//sleeping, awake, flying, fly end;
    	if(this.isAnimationPlaying(3) || this.isAnimationPlaying(4) || this.isAnimationPlaying(8) || this.isAnimationPlaying(9))
    	{
    		//prevent moving in horizontal;
    		pTravelVector = new Vec3(0.0F, pTravelVector.y, 0.0F);
    		AnimalUtil.travel(this, pTravelVector, 0.1F);
    		return;
    	}
    	super.travel(pTravelVector);
    }
    
    @Override
    public boolean hurt(DamageSource pSource, float pAmount) 
    {
    	//punch, roar, land;
    	if(this.isAnimationPlaying(1) || this.isAnimationPlaying(3) || this.isAnimationPlaying(6))
    	{
    		pAmount *= 0.5F;
    	}
    	return super.hurt(pSource, pAmount);
    }
    
    //no fall damage;
    @Override
    protected void checkFallDamage(double pY, boolean pOnGround, BlockState pState, BlockPos pPos)
    {
    	
    }
    
    //copy of super method, increased from 2.0F -> 5.0F;
    @Override
    public double getMeleeAttackRangeSqr(LivingEntity pEntity)
    {
    	return this.getBbWidth() * 5.0F * this.getBbWidth() * 5.0F + pEntity.getBbWidth();
    }
    
    //copied from Creeper;
    @Override
    protected void dropCustomDeathLoot(DamageSource pSource, int pLooting, boolean pRecentlyHit) 
    {
    	super.dropCustomDeathLoot(pSource, pLooting, pRecentlyHit);
        Entity entity = pSource.getEntity();
        if(entity != this && entity instanceof Creeper creeper) 
        {
        	if(creeper.canDropMobsSkull()) 
        	{
        		creeper.increaseDroppedSkulls();
        		this.spawnAtLocation(CrypticItems.HOWLER_HEAD.get());
        	}
        }
    }
    
    @Override
    public boolean canMoveToTarget()
    {
    	//sleeping, falling, flying;
    	if(this.isAnimationPlaying(3) || this.isAnimationPlaying(5) || this.isAnimationPlaying(8))
    	{
    		return false;
    	}
    	return super.canMoveToTarget();
    }
    
    @Override
    public boolean canUse()
    {
    	//sleeping, falling, flying;
    	if(this.isAnimationPlaying(3) || this.isAnimationPlaying(5) || this.isAnimationPlaying(8))
    	{
    		return false;
    	}
    	return super.canUse();
    }
    
    @Override
    protected SoundEvent getAmbientSound() 
    {
    	//sleeping;
    	if(this.isAnimationPlaying(3))
    	{
    		return CrypticSounds.HOWLER_SLEEP.get();
    	}
    	return CrypticSounds.HOWLER_IDLE.get();
    }
    
    @Override
    protected SoundEvent getHurtSound(DamageSource pDamageSource) 
    {
    	return CrypticSounds.HOWLER_HURT.get();
    }
    
    @Override
    protected SoundEvent getDeathSound() 
    {
    	return CrypticSounds.HOWLER_DEATH.get();
    }
    
    @Override
    public int getAmbientSoundInterval() 
    {
    	return 120;
    }
    
    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) 
    {
    	super.addAdditionalSaveData(pCompound);
    	pCompound.put("SleepPos", NbtUtils.writeBlockPos(this.getSleepPos()));
    }
    
    @Override
    public void readAdditionalSaveData(CompoundTag pCompound)
    {
    	super.readAdditionalSaveData(pCompound);
    	this.setSleepPos(NbtUtils.readBlockPos(pCompound.getCompound("SleepPos")));
    }
    
    public void setSleepPos(BlockPos value)
    {
    	this.entityData.set(SLEEP_POS, value);
    }
    
    public BlockPos getSleepPos()
    {
    	return this.entityData.get(SLEEP_POS);
    }
    
    public static boolean checkHowlerSpawnRules(EntityType<? extends Monster> pType, ServerLevelAccessor pLevel, MobSpawnType pSpawnType, BlockPos pPos, RandomSource pRandom)
    {
    	BlockPos ceilingPos = GroundPos.getCeilingPos(pLevel, pPos.getX(), pPos.getY(), pPos.getZ());
    	BlockPos groundPos = GroundPos.getGroundPos(pLevel,  pPos.getX(), pPos.getY(), pPos.getZ());
    	float rel = pPos.getY() - ceilingPos.getY();
    	float dist = Mth.sqrt((float) (rel * rel));
    	return !pLevel.getBiome(pPos).is(Biomes.DEEP_DARK) && pPos.getY() < 0 && dist >= 8.0F && !pLevel.canSeeSky(ceilingPos) && !pLevel.canSeeSky(groundPos) && pLevel.getDifficulty() != Difficulty.PEACEFUL && isDarkEnoughToSpawn(pLevel, pPos, pRandom) && checkMobSpawnRules(pType, pLevel, pSpawnType, pPos, pRandom);
    }
}