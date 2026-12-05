package com.min01.crypticfoes.entity.living;

import com.min01.crypticfoes.api.ai.goal.LookAtTargetGoal;
import com.min01.crypticfoes.api.ai.goal.MoveToTargetGoal;
import com.min01.crypticfoes.api.animation.AdvancedAnimationState;
import com.min01.crypticfoes.api.entity.animatable.AbstractAnimatableMonster;
import com.min01.crypticfoes.api.misc.GroundPos;
import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.entity.ai.goal.HowlerNearestAttackableTargetGoal;
import com.min01.crypticfoes.entity.ai.goal.HowlerPunchGoal;
import com.min01.crypticfoes.entity.ai.goal.HowlerRoarGoal;
import com.min01.crypticfoes.item.CrypticItems;
import com.min01.crypticfoes.sound.CrypticSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Creeper;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biomes;

public class HowlerEntity extends AbstractAnimatableMonster
{
	private static final EntityDataAccessor<BlockPos> SLEEP_POS = SynchedEntityData.defineId(HowlerEntity.class, EntityDataSerializers.BLOCK_POS);

	public final AdvancedAnimationState idleAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState walkAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState sleepAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState awakeAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState fallAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState landAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState roarAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState blinkAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState punchAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState flyAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState flyStartAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState flyEndAnimationState = new AdvancedAnimationState(this);
	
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
    	this.goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, 0.5F));
        this.goalSelector.addGoal(1, new MoveToTargetGoal<>(this));
        this.goalSelector.addGoal(1, new LookAtTargetGoal<>(this));
        this.goalSelector.addGoal(0, new HowlerPunchGoal(this));
        this.goalSelector.addGoal(0, new HowlerRoarGoal(this));
        this.targetSelector.addGoal(0, new HurtByTargetGoal(this));
        this.targetSelector.addGoal(1, new HowlerNearestAttackableTargetGoal<>(this, Player.class, true) );
    }
    
    @Override
    protected void defineSynchedData()
    {
    	super.defineSynchedData();
    	this.entityData.define(SLEEP_POS, BlockPos.ZERO);
    }
    
    @Override
    public void tick() 
    {
    	super.tick();
    	this.resetFallDistance();
    }
    
    @Override
    public void onAnimationTick()
    {
    	float threshold = 1.0E-2F;
		this.idleAnimationState.animateWhen(!this.isAnimationPlaying() && !CommonUtil.isMoving(this, threshold), this.tickCount);
		this.walkAnimationState.animateWhen(!this.isAnimationPlaying() && CommonUtil.isMoving(this, threshold), this.tickCount);
		this.punchAnimationState.animateWhen(this.isAnimationPlaying(1), this.tickCount);
		this.roarAnimationState.animateWhen(this.isAnimationPlaying(2), this.tickCount);
    }
    
    //copy super method, increased from 2.0F -> 5.0F;
    @Override
    public double getMeleeAttackRangeSqr(LivingEntity pEntity)
    {
    	return this.getBbWidth() * 5.0F * this.getBbWidth() * 5.0F + pEntity.getBbWidth();
    }
    
    //vanilla method;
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
    public boolean canUse()
    {
    	if(this.isHowlerSleeping())
    	{
    		return false;
    	}
    	return super.canUse();
    }
    
    @Override
    protected SoundEvent getAmbientSound() 
    {
    	if(this.isHowlerSleeping())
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

    public boolean isHowlerSleeping()
    {
    	return this.getAnimationState() == 3;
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