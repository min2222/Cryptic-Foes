package com.min01.crypticfoes.entity.projectile;

import java.util.List;

import com.min01.crypticfoes.api.entity.ownable.AbstractThrowableProjectile;
import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.effect.CrypticMobEffects;
import com.min01.crypticfoes.item.CrypticItems;
import com.min01.crypticfoes.item.component.CrypticDataComponentTypes;
import com.min01.crypticfoes.item.component.HornCharge;
import com.min01.crypticfoes.tags.CrypticBlockTags;
import com.min01.crypticfoes.tags.CrypticEntityTypeTags;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySelector;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ThrowableProjectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;

public class HowlerScreamEntity extends AbstractThrowableProjectile
{
	private static final EntityDataAccessor<Integer> STUN_DURATION = SynchedEntityData.defineId(HowlerScreamEntity.class, EntityDataSerializers.INT);
	private static final EntityDataAccessor<Float> RANGE = SynchedEntityData.defineId(HowlerScreamEntity.class, EntityDataSerializers.FLOAT);
	
	public float alpha = 1.0F;
	
	public HowlerScreamEntity(EntityType<? extends ThrowableProjectile> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
		this.setNoGravity(true);
	}

	@Override
	protected void defineSynchedData(SynchedEntityData.Builder builder) 
	{
		super.defineSynchedData(builder);
		builder.define(STUN_DURATION, 160);
		builder.define(RANGE, 0.03F);
	}
	
	@Override
	public void tick()
	{
		super.tick();
		//always refresh;
		this.refreshDimensions();
		
		this.alpha -= this.getRange();
		this.alpha = Mth.clamp(this.alpha, 0.0F, 1.0F);
		if(this.alpha <= 0.0F)
		{
			this.discard();
		}
		
		List<LivingEntity> list = this.level.getEntitiesOfClass(LivingEntity.class, this.getBoundingBox().inflate(this.getScreamScale()), this::canHit);
		list.forEach(t -> 
		{
			if(t.addEffect(new MobEffectInstance(CrypticMobEffects.STUNNED, this.getStunDuration())))
			{
				this.addStunCount();
			}
		});
	}
	
	//don't use super method;
	public float getScreamScale()
	{
		return Mth.clamp(0.25F + (this.tickCount * 0.08F), 0.0F, 3.0F);
	}

	public void addStunCount()
	{
		if(this.getOwner() instanceof Player player)
		{
			ItemStack stack = player.getItemInHand(player.getUsedItemHand());
			if(stack.is(CrypticItems.MONSTROUS_HORN.get()))
			{
				HornCharge hornCharge = stack.get(CrypticDataComponentTypes.HORN_CHARGE);
				int stunCount = hornCharge.stunCount();
				stack.set(CrypticDataComponentTypes.HORN_CHARGE, hornCharge.setStunCount(stunCount + 1));
				if(stunCount >= 10 && player instanceof ServerPlayer serverPlayer)
				{
		            CommonUtil.awardAdvancement(serverPlayer, "crypticfoes:stunning_speech");
				}
			}
		}
	}
	
	@Override
	public boolean canHit(Entity entity)
	{
		if(entity.getType().is(CrypticEntityTypeTags.RESIST_TO_STUN))
		{
			return false;
		}
		//don't refresh duration;
		if(entity instanceof LivingEntity living && living.hasEffect(CrypticMobEffects.STUNNED))
		{
			return false;
		}
		return super.canHit(entity) && EntitySelector.NO_CREATIVE_OR_SPECTATOR.test(entity);
	}
	
	@Override
	protected void onHitBlock(BlockHitResult pResult)
	{
		super.onHitBlock(pResult);
		BlockPos blockPos = pResult.getBlockPos();
		BlockState state = this.level.getBlockState(blockPos);
		if(!this.level.isClientSide)
		{
			if(state.is(CrypticBlockTags.BREAKABLE_BY_SCREAM) && this.mayInteract(this.level, blockPos) && this.getDeltaMovement().length() > 0.6D) 
			{
				this.level.destroyBlock(blockPos, true);
			}
		}
	}
	
	@Override
	protected void updateRotation()
	{
		
	}
	
	@Override
	public boolean isInWater() 
	{
		return false;
	}
	
	@Override
	public void addAdditionalSaveData(CompoundTag pCompound) 
	{
		super.addAdditionalSaveData(pCompound);
		pCompound.putInt("StunDuration", this.getStunDuration());
		pCompound.putFloat("Range", this.getRange());
	}
	
	@Override
	public void readAdditionalSaveData(CompoundTag pCompound) 
	{
		super.readAdditionalSaveData(pCompound);
		this.setStunDuration(pCompound.getInt("StunDuration"));
		this.setRange(pCompound.getFloat("Range"));
	}
	
	public void setStunDuration(int duration)
	{
		this.entityData.set(STUN_DURATION, duration);
	}
	
	public int getStunDuration()
	{
		return this.entityData.get(STUN_DURATION);
	}
	
	public void setRange(float range)
	{
		this.entityData.set(RANGE, range);
	}
	
	public float getRange()
	{
		return this.entityData.get(RANGE);
	}
}
