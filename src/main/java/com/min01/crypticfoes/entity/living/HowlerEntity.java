package com.min01.crypticfoes.entity.living;

import java.util.List;

import com.min01.crypticfoes.api.ai.goal.LookAtTargetGoal;
import com.min01.crypticfoes.api.ai.goal.MoveToTargetGoal;
import com.min01.crypticfoes.api.animation.AdvancedAnimationState;
import com.min01.crypticfoes.api.client.ModelPartPos;
import com.min01.crypticfoes.api.client.ModelPartPos.IModelPartPos;
import com.min01.crypticfoes.api.entity.CameraShakeEntity;
import com.min01.crypticfoes.api.entity.animatable.AbstractAnimatableMonster;
import com.min01.crypticfoes.api.misc.GroundPos;
import com.min01.crypticfoes.api.particle.OverrideParticleOption;
import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.config.CrypticConfig;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.entity.ai.goal.HowlerNearestAttackableTargetGoal;
import com.min01.crypticfoes.entity.ai.goal.HowlerPunchGoal;
import com.min01.crypticfoes.entity.ai.goal.HowlerRandomLookAroundGoal;
import com.min01.crypticfoes.entity.ai.goal.HowlerRoarGoal;
import com.min01.crypticfoes.entity.ai.goal.HowlerWaterAvoidingRandomStrollGoal;
import com.min01.crypticfoes.entity.projectile.HowlerScreamEntity;
import com.min01.crypticfoes.item.CrypticItems;
import com.min01.crypticfoes.particle.CrypticParticles;
import com.min01.crypticfoes.sound.CrypticSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.control.LookControl;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.fluids.FluidType;

public class HowlerEntity extends AbstractAnimatableMonster implements IModelPartPos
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

	protected final ModelPartPos modelPartPos = new ModelPartPos();
	
	//transient data;
	private int ambientTick;
	private int targetTick;
	
	public HowlerEntity(EntityType<? extends Monster> pEntityType, Level pLevel) 
	{
		super(pEntityType, pLevel);
		this.lookControl = new HowlerLookControl(this);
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
    	this.goalSelector.addGoal(10, new HowlerRandomLookAroundGoal(this));
    	this.goalSelector.addGoal(10, new HowlerWaterAvoidingRandomStrollGoal(this, 0.5F));
        this.goalSelector.addGoal(1, new MoveToTargetGoal<>(this));
        this.goalSelector.addGoal(1, new LookAtTargetGoal<>(this));
        this.goalSelector.addGoal(0, new HowlerPunchGoal(this));
        this.goalSelector.addGoal(0, new HowlerRoarGoal(this));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new HowlerNearestAttackableTargetGoal<>(this, Player.class, true));
    }
    
    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder)
    {
    	super.defineSynchedData(builder);
    	builder.define(SLEEP_POS, BlockPos.ZERO);
    }
    
    @Override
    public void tick()
    {
    	super.tick();
    	
    	if(CrypticConfig.debugHowlerRange.get())
    	{
    		//debug;
    		CommonUtil.spawnDebugParticle(this.level, this.getTargetSearchArea());
    	}

    	//roar, sleeping;
    	if(this.isAnimationPlaying(2))
    	{
    		CommonUtil.syncBodyToHead(this);
    		int passedTick = this.getPassedTick(CommonUtil.convertToTick(4.625F));
    		int delay = CommonUtil.convertToTick(2.25F);
    		
    		if(passedTick == delay)
    		{
    			this.playSound(CrypticSounds.HOWLER_SCREAM.get(), 4.0F, 1.0F);
    		}
    		
    		if(passedTick >= delay && this.getAnimationTick() >= 23) 
        	{
    			ModelPartPos modelPartPos = this.getModelPartPos();
    			HowlerScreamEntity scream = new HowlerScreamEntity(CrypticEntities.HOWLER_SCREAM.get(), this.level);
    			scream.setOwner(this);
    			scream.setPos(modelPartPos.getPos("head"));
    			scream.shootFromRotation(this, this.getXRot(), this.getYHeadRot(), 0.0F, 0.8F, 1.0F);
    			scream.setNoGravity(true);
    			this.level.addFreshEntity(scream);
        	}
    	}
    	
    	//sleeping;
    	if(this.isAnimationPlaying(3))
    	{
    		//reset xRot;
    		this.setXRot(0.0F);
    		BlockPos sleepPos = this.getSleepPos();
    		//if sleeping pos is not valid block;
    		if(!this.level.getBlockState(sleepPos).isCollisionShapeFullBlock(this.level, sleepPos))
    		{
    			//skip awake and immediately falling;
        		this.setAnimationState(5);
    		}
    	}
    	
		//fly start;
		if(this.isAnimationPlaying(7))
		{
			//prevent moving;
			this.getNavigation().stop();
		}
		
		//flying;
		if(this.isAnimationPlaying(8))
		{
			//prevent moving;
			this.getNavigation().stop();
			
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
				this.setAnimationTick(CommonUtil.convertToTick(1.75F));
			}
		}
		
		//falling;
		if(this.isAnimationPlaying(5))
		{
			if(this.onGround())
			{
				//land;
	    		this.land();
			}
		}
    }
    
    @Override
    protected void customServerAiStep()
    {
		//target is invalid;
		if(this.getTarget() == null || !this.getTarget().isAlive())
		{
    		if(this.targetTick++ >= 200)
    		{
    			this.targetTick = 0;
    			if(!this.level.canSeeSky(this.blockPosition()) && this.onGround() && !this.isAnimationPlaying())
    			{
    	   			BlockPos ceilingPos = GroundPos.getCeilingPos(this.level, this.position());
        			if(!this.level.canSeeSky(ceilingPos) && CommonUtil.verticalDistanceTo(this.getY(), ceilingPos.getY()) >= 8.0F)
        			{
            			this.setSleepPos(ceilingPos);
            			
            			//fly start;
            			this.setAnimationState(7);
            			this.setAnimationTick(CommonUtil.convertToTick(2.2917F));
            			
            			this.getNavigation().stop();
                		this.playSound(CrypticSounds.HOWLER_FLY_START.get());
        			}
    			}
    		}
		}
    }
    
    @Override
    public void onAnimationTick()
    {
    	double threshold = 2.5000003E-5D;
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

		if(this.ambientTick-- <= 0)
		{
    		this.blinkAnimationState.stop();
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
    		CommonUtil.travel(this, pTravelVector, 0.1F);
    		return;
    	}
    	super.travel(pTravelVector);
    }
    
    @Override
    public boolean hurt(DamageSource pSource, float pAmount) 
    {
    	//punch, roar, land;
    	if(this.isAnimationPlaying(1) || this.isAnimationPlaying(2) || this.isAnimationPlaying(6))
    	{
    		pAmount *= 0.5F;
    	}
    	if(pSource.getDirectEntity() != null)
    	{
    		this.awake();
    	}
    	return super.hurt(pSource, pAmount);
    }
    
    //prevent being pushed;
    @Override
    public void push(double pX, double pY, double pZ)
    {
    	//sleeping, awake, fly start, flying, fly end;
    	if(this.isAnimationPlaying(3) || this.isAnimationPlaying(4) || this.isAnimationPlaying(7) || this.isAnimationPlaying(8) || this.isAnimationPlaying(9))
    	{
    		return;
    	}
    	super.push(pX, pY, pZ);
    }

    //prevent being pushed by fluid;
    @Override
    public boolean isPushedByFluid(FluidType type)
    {
    	//sleeping, awake, fly start, flying, fly end;
    	if(this.isAnimationPlaying(3) || this.isAnimationPlaying(4) || this.isAnimationPlaying(7) || this.isAnimationPlaying(8) || this.isAnimationPlaying(9))
    	{
    		return false;
    	}
    	return super.isPushedByFluid(type);
    }
    
    //no fall damage;
    @Override
    protected void checkFallDamage(double pY, boolean pOnGround, BlockState pState, BlockPos pPos)
    {
    	
    }
    
    @Override
    protected AABB getAttackBoundingBox()
    {
    	//originally (in 1.20.1) 2.0F -> 5.0F;
    	//increased 3.0 and inflate scale box by both direction so divided by 2;
    	return super.getAttackBoundingBox().inflate(1.5F);
    }
    
    //copied from Creeper;
    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource damageSource, boolean recentlyHit)
    {
    	super.dropCustomDeathLoot(level, damageSource, recentlyHit);
        Entity entity = damageSource.getEntity();
        if(entity != this && entity instanceof Creeper creeper && creeper.canDropMobsSkull()) 
        {
    		creeper.increaseDroppedSkulls();
    		this.spawnAtLocation(CrypticItems.HOWLER_HEAD.get());
        }
    }
    
    @Override
    public boolean canMoveToTarget()
    {
    	return !this.isAnimationPlaying();
    }
    
    @Override
    public void playAmbientSound()
    {
    	//sleeping;
    	if(this.isAnimationPlaying(3))
    	{
    		//higher volume (range);
            this.playSound(this.getAmbientSound(), 3.0F, this.getVoicePitch());
    	}
    	else
    	{
        	super.playAmbientSound();
        	if(this.ambientTick <= 0)
        	{
        		this.ambientTick = 10;
    			this.blinkAnimationState.startIfStopped(this.tickCount);
        	}
    	}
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
    protected BodyRotationControl createBodyControl()
    {
    	return new HowlerBodyRotationControl(this);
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
    	NbtUtils.readBlockPos(pCompound, "SleepPos").ifPresent(t -> this.setSleepPos(t));
    }
    
    @Override
    public ModelPartPos getModelPartPos()
    {
    	return this.modelPartPos;
    }
    
    public AABB getTargetSearchArea()
    {
		double size = 15.0D / 2.0D;
		BlockPos groundPos = GroundPos.getGroundPos(this.level, this.position());
		double y = groundPos.above().getY();
		if(CrypticConfig.useFullHowlerRange.get()) 
		{
			return new AABB(this.getX() - size, groundPos.above().getY(), this.getZ() - size, this.getX() + size, this.getSleepPos().getY(), this.getZ() + size);
		}
		return new AABB(this.getX() - size, y, this.getZ() - size, this.getX() + size, y + (size * 2), this.getZ() + size);
    }
    
    public void awake()
    {
    	this.targetTick = 0;
    	
		//sleeping;
		if(this.isAnimationPlaying(3))
		{
			//awake;
			this.setAnimationState(4);
			this.setAnimationTick(CommonUtil.convertToTick(3.3333F));
		}
    }
    
    public void land()
    {
		//land;
		this.setAnimationState(6);
		this.setAnimationTick(CommonUtil.convertToTick(2.125F));
		
		//shockwave;
    	CameraShakeEntity.cameraShake(this.level, this.position(), 15.0F, 0.25F, 0, 20);
    	this.playSound(CrypticSounds.HOWLER_LAND.get(), 4.0F, 1.0F);
    	List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(3.0F), t -> !(t instanceof HowlerEntity));
    	list.forEach(t -> 
    	{
    		Vec3 motion = CommonUtil.getVectorToward(this.position(), t.position().add(0.0F, 1.0F, 0.0F), 1.0F);
    		t.push(motion.x, motion.y, motion.z);
    		t.hurtMarked = true;
    	});
    	if(this.level instanceof ServerLevel serverLevel)
    	{
    		serverLevel.sendParticles(new BlockParticleOption(CrypticParticles.DUST_PILLAR.get(), this.getBlockStateOn()), this.getX(), this.getY(), this.getZ(), 50, 1.0F, 0.0F, 1.0F, 0.0F);
    		serverLevel.sendParticles(new OverrideParticleOption(CrypticParticles.HOWLER_SHOCKWAVE.get(), 20), this.getX(), this.getY() + 0.01F, this.getZ(), 1, 0.0F, 0.0F, 0.0F, 0.0F);
    	}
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
    	float dist = CommonUtil.verticalDistanceTo(pPos.getY(), ceilingPos.getY());
    	return !pLevel.getBiome(pPos).is(Biomes.DEEP_DARK) && pPos.getY() < 0 && dist >= 8.0F && !pLevel.canSeeSky(ceilingPos) && !pLevel.canSeeSky(pPos) && pLevel.getDifficulty() != Difficulty.PEACEFUL && isDarkEnoughToSpawn(pLevel, pPos, pRandom) && checkMobSpawnRules(pType, pLevel, pSpawnType, pPos, pRandom);
    }
    
    public class HowlerBodyRotationControl extends BodyRotationControl
    {
		public HowlerBodyRotationControl(Mob pMob)
		{
			super(pMob);
		}
    	
		@Override
		public void clientTick()
		{
			//sleeping, fly start, flying;
			if(!HowlerEntity.this.isAnimationPlaying(3) && !HowlerEntity.this.isAnimationPlaying(7) && !HowlerEntity.this.isAnimationPlaying(8))
			{
				super.clientTick();
			}
		}
    }
    
    public class HowlerLookControl extends LookControl
    {
		public HowlerLookControl(Mob pMob)
		{
			super(pMob);
		}
    	
		@Override
		public void tick()
		{
			//sleeping, fly start, flying;
			if(!HowlerEntity.this.isAnimationPlaying(3) && !HowlerEntity.this.isAnimationPlaying(7) && !HowlerEntity.this.isAnimationPlaying(8))
			{
				super.tick();
			}
		}
    }
}