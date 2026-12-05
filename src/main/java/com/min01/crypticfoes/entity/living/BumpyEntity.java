package com.min01.crypticfoes.entity.living;

import com.min01.crypticfoes.api.ai.goal.LookAtTargetGoal;
import com.min01.crypticfoes.api.ai.goal.MoveToTargetGoal;
import com.min01.crypticfoes.api.animation.AdvancedAnimationState;
import com.min01.crypticfoes.api.entity.animatable.AbstractAnimatableCreature;
import com.min01.crypticfoes.misc.CrypticEntityDataSerializers;
import com.min01.crypticfoes.util.CrypticUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.control.BodyRotationControl;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.NearestAttackableTargetGoal;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.phys.Vec3;

public class BumpyEntity extends AbstractAnimatableCreature
{
	private static final EntityDataAccessor<Integer> HIT_TIME = SynchedEntityData.defineId(BumpyEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Vec3> RAM_POS = SynchedEntityData.defineId(BumpyEntity.class, CrypticEntityDataSerializers.VEC3.get());
	
	public final AdvancedAnimationState idleAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState walkAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState blockingAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState bumpAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState roar1AnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState roar2AnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState rollStart1AnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState rollStart2AnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState rollAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState rollEndAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState stunnedStartAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState stunnedIdleAnimationState = new AdvancedAnimationState(this);
	public final AdvancedAnimationState stunnedEndAnimationState = new AdvancedAnimationState(this);

	public BumpyEntity(EntityType<? extends PathfinderMob> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
		this.setMaxUpStep(1.0F);
	}
	
    public static AttributeSupplier.Builder createAttributes()
    {
        return Mob.createMobAttributes()
    			.add(Attributes.MAX_HEALTH, 20.0F)
    			.add(Attributes.ARMOR, 15.0F)
    			.add(Attributes.KNOCKBACK_RESISTANCE, 1.0F)
    			.add(Attributes.ATTACK_DAMAGE, 6.0F)
    			.add(Attributes.MOVEMENT_SPEED, 0.2F)
    			.add(Attributes.FOLLOW_RANGE, 40.0F);
    }
    
    @Override
    protected void registerGoals()
    {
    	this.goalSelector.addGoal(10, new WaterAvoidingRandomStrollGoal(this, 1.0F));
    	this.goalSelector.addGoal(1, new MoveToTargetGoal<>(this));
    	this.goalSelector.addGoal(1, new LookAtTargetGoal<>(this));
    	this.targetSelector.addGoal(0, new NearestAttackableTargetGoal<>(this, Player.class, false)
    	{
    		@Override
    		public void start() 
    		{
    			super.start();
    			//TODO roar;
    		}
    	});
    }
    
    @Override
    public boolean canAttack(LivingEntity pTarget)
    {
    	return super.canAttack(pTarget) && (CrypticUtil.isNight(this.level) || this.getHitTime() >= 3);
    }
    
    @Override
    protected void defineSynchedData() 
    {
    	super.defineSynchedData();
    	this.entityData.define(HIT_TIME, 0);
    	this.entityData.define(RAM_POS, Vec3.ZERO);
    }
    
    @Override
    public void tick() 
    {
    	super.tick();
    }
    
    @Override
    public void onAnimationTick()
    {
    	float threshold = 2.5000003E-7F; 
		this.idleAnimationState.animateWhen(!this.isAnimationPlaying() && !CrypticUtil.isMoving(this, threshold), this.tickCount);
		this.walkAnimationState.animateWhen(!this.isAnimationPlaying() && CrypticUtil.isMoving(this, threshold), this.tickCount);
    }
    
    @Override
    public boolean canBeCollidedWith()
    {
    	return true;
    }
    
    @Override
    protected BodyRotationControl createBodyControl()
    {
    	return new BumpyBodyRotationControl(this);
    }
    
    @Override
    public boolean canCollideWith(Entity pEntity) 
    {
    	return super.canCollideWith(pEntity) && !(pEntity instanceof BumpyEntity);
    }
    
    public static boolean checkBumpySpawnRules(EntityType<? extends PathfinderMob> pType, ServerLevelAccessor pLevel, MobSpawnType pSpawnType, BlockPos pPos, RandomSource pRandom)
    {
    	return CrypticUtil.isNight(pLevel) && checkMobSpawnRules(pType, pLevel, pSpawnType, pPos, pRandom);
    }
    
    @Override
    public void addAdditionalSaveData(CompoundTag pCompound) 
    {
    	super.addAdditionalSaveData(pCompound);
    	pCompound.putInt("HitTime", this.getHitTime());
    }
    
    @Override
    public void readAdditionalSaveData(CompoundTag pCompound)
    {
    	super.readAdditionalSaveData(pCompound);
    }
    
    public void setHitTime(int value)
    {
    	this.entityData.set(HIT_TIME, value);
    }
    
    public int getHitTime()
    {
    	return this.entityData.get(HIT_TIME);
    }
    
    public void setRamPos(Vec3 pos)
    {
    	this.entityData.set(RAM_POS, pos);
    }
    
    public Vec3 getRamPos()
    {
    	return this.entityData.get(RAM_POS);
    }
    
    public class BumpyBodyRotationControl extends BodyRotationControl
    {
		public BumpyBodyRotationControl(BumpyEntity pMob) 
		{
			super(pMob);
		}
    	
		@Override
		public void clientTick() 
		{
			if(BumpyEntity.this.getAnimationState() != 8 && BumpyEntity.this.getAnimationState() != 9 && BumpyEntity.this.getAnimationState() != 10)
			{
				super.clientTick();
			}
		}
    }
}
