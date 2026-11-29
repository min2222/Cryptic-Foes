package com.min01.crypticfoes.util;

import java.util.Iterator;
import java.util.UUID;
import java.util.function.Consumer;
import java.util.function.Supplier;

import org.joml.Math;

import com.google.common.base.Predicate;
import com.min01.crypticfoes.mixin.LevelInvoker;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementProgress;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.commands.arguments.EntityAnchorArgument.Anchor;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.PathfinderMob;
import net.minecraft.world.entity.TamableAnimal;
import net.minecraft.world.entity.ai.util.DefaultRandomPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec2;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.common.util.LogicalSidedProvider;
import net.minecraftforge.fml.LogicalSide;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.network.NetworkDirection;
import net.minecraftforge.network.NetworkEvent;

public class CrypticUtil 
{
	public static void getClientLevel(Consumer<Level> consumer)
	{
		LogicalSidedProvider.CLIENTWORLD.get(LogicalSide.CLIENT).filter(ClientLevel.class::isInstance).ifPresent(level -> 
		{
			consumer.accept(level);
		});
	}
	
	public static void handlePacket(Supplier<NetworkEvent.Context> supplier, LogicalSide side, Consumer<NetworkEvent.Context> consumer)
	{
		NetworkEvent.Context ctx = supplier.get();
		ctx.enqueueWork(() ->
		{
			NetworkDirection direction = ctx.getDirection();
			LogicalSide receptionSide = direction.getReceptionSide();
			if(side.isClient() && !receptionSide.isClient())
			{
				return;
			}
			if(side.isServer() && !receptionSide.isServer())
			{
				return;
			}
			consumer.accept(ctx);
		});
		ctx.setPacketHandled(true);
	}
    
	//basic traveling for swimming & flying mobs;
    public static void travel(Mob mob, Vec3 pTravelVector, float speedModifier)
    {
    	if(mob.isEffectiveAi())
    	{
    		mob.moveRelative(speedModifier, pTravelVector);
    		mob.move(MoverType.SELF, mob.getDeltaMovement());
    		mob.setDeltaMovement(mob.getDeltaMovement().scale(0.9F));
    	}
    	//includeHeight is true;
    	mob.calculateEntityAnimation(true);
    }
    
	//copied from WaterAnimal;
	public static void handleAirSupply(Mob mob, int airSupply) 
	{
		if(mob.isAlive() && !mob.isInWaterOrBubble())
		{
			mob.setAirSupply(airSupply - 1);
			if(mob.getAirSupply() == -20)
			{
				mob.setAirSupply(0);
				mob.hurt(mob.damageSources().drown(), 2.0F);
			}
		} 
		else 
		{
			mob.setAirSupply(mob.getMaxAirSupply());
		}
	}
	
	public static void spawnDebugParticle(Level level, AABB aabb)
	{
		spawnDebugParticle(level, aabb, ParticleTypes.FLAME);
	}

	//for visualize attack AABB;
	public static void spawnDebugParticle(Level level, AABB aabb, ParticleOptions particle)
	{
		if(level instanceof ServerLevel serverLevel)
		{
			for(double x = aabb.minX; x < aabb.maxX; x++)
			{
				for(double y = aabb.minY; y < aabb.maxY; y++)
				{
					for(double z = aabb.minZ; z < aabb.maxZ; z++)
					{
						serverLevel.sendParticles(particle, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
					}
				}
			}
		}
	}
	
	public static void syncBodyToHead(LivingEntity entity)
	{
		entity.yBodyRot = entity.yHeadRot;
	}

	//originally Entity#getBlockPosBelowThatAffectsMyMovement, but it's protected;
	public static double getSpeedToward(Entity entity, Vec3 start, Vec3 end)
	{
		return getSpeedToward(entity, entity.blockPosition().below(), start, end);
	}
	
	public static double getSpeedToward(Entity entity, BlockPos belowPos, Vec3 start, Vec3 end)
	{
		float friction = entity.level.getBlockState(belowPos).getFriction(entity.level, belowPos, entity);
		//default friction if not on ground;
		return getSpeedToward(start, end, !entity.onGround() ? 0.6F : friction);
	}

	public static double getSpeedToward(Vec3 start, Vec3 end, float friction)
	{
		//0.91F = fixed value inside LivingEntity#travel;
		Vec3 dir = end.subtract(start);
		return dir.horizontalDistance() * (1 - friction * 0.91F);
	}
	
	public static Vec3 getVectorToward(Vec3 start, Vec3 end, double speed)
	{
		return end.subtract(start).normalize().scale(speed);
	}
	
	public static boolean isArmorFullset(Player player, Predicate<ArmorItem> predicate)
	{
		Iterator<ItemStack> iterator = player.getArmorSlots().iterator();
		int i = 0;
		while(iterator.hasNext())
		{
			ItemStack stack = iterator.next();
			if(stack.getItem() instanceof ArmorItem armor && predicate.test(armor))
			{
				i++;
			}
		}
		return i >= 4;
	}
	
	public static LevelEntityGetter<Entity> getEntityGetter(Level level)
	{
		return ((LevelInvoker) level).crypticfoes$invoke_getEntities();
	}

	//for get entity by uuid in client side;
	public static Entity getEntityByUUID(Level level, UUID uuid)
	{
		LevelEntityGetter<Entity> getter = getEntityGetter(level);
		return getter.get(uuid);
	}
	
	public static void flop(LivingEntity entity)
	{
		flop(entity, SoundEvents.COD_FLOP, 1.0F, entity.getVoicePitch(), 0.5F);
	}
	
	//copied from AbstractFish
	public static void flop(LivingEntity entity, SoundEvent sound, float volume, float pitch, float yMotion)
	{
        if(!entity.isInWater() && entity.onGround() && entity.verticalCollision) 
        {
        	RandomSource random = entity.getRandom();
        	Vec3 motion = new Vec3((random.nextFloat() * 2.0F - 1.0F) * 0.05F, yMotion, (random.nextFloat() * 2.0F - 1.0F) * 0.05F);
        	entity.addDeltaMovement(motion);
        	entity.setOnGround(false);
        	entity.hasImpulse = true;
        	entity.playSound(sound, volume, pitch);
        }
	}
	
    public static void runAway(PathfinderMob mob, Vec3 pos)
    {
    	runAway(mob, pos, DefaultRandomPos.getPosAway(mob, 16, 7, pos), 2.0F, mob instanceof TamableAnimal animal ? !animal.isInSittingPose() : true);
    }
	
    //alex's caves method;
    public static void runAway(PathfinderMob mob, Vec3 pos, Vec3 awayPos, float speed, boolean canRun)
    {
    	if(canRun)
    	{
            mob.setTarget(null);
            mob.setLastHurtByMob(null);
            if(awayPos != null)
            {
                mob.getNavigation().moveTo(awayPos.x, awayPos.y, awayPos.z, speed);
            }
    	}
    }

    //copied from LivingEntity;
	public static boolean isDamageSourceBlocked(DamageSource source, LivingEntity living, Predicate<Entity> predicate, Predicate<Item> itemPredicate) 
	{
		Entity entity = source.getDirectEntity();
		if(entity instanceof AbstractArrow arrow && arrow.getPierceLevel() > 0) 
		{
			return false;
		}
		if(predicate.test(entity) && !source.is(DamageTypeTags.BYPASSES_SHIELD) && isBlocking(living, itemPredicate))
		{
			Vec3 sourcePosition = source.getSourcePosition();
			if(sourcePosition != null)
			{
				Vec3 view = living.getViewVector(1.0F);
				Vec3 to = sourcePosition.vectorTo(living.position()).normalize();
				to = new Vec3(to.x, 0.0D, to.z);
				if(to.dot(view) < 0.0D)
				{
					return true;
				}
			}
		}
		return false;
	}
    
    //copied from LivingEntity;
	public static boolean isBlocking(LivingEntity living, Predicate<Item> predicate)
	{
		ItemStack stack = living.getUseItem();
		if(living.isUsingItem() && !stack.isEmpty()) 
		{
			Item item = stack.getItem();
			if(!predicate.test(item)) 
			{
				return false;
			}
			else
			{
				return item.getUseDuration(stack) - living.getUseItemRemainingTicks() >= 5;
			}
		}
		else
		{
			return false;
		}
	}
	
	//copied from WaterAnimal;
	public static boolean checkWaterSpawnRules(EntityType<?> pType, ServerLevelAccessor pServerLevel, MobSpawnType pSpawnType, BlockPos pPos, RandomSource pRandom) 
    {
		return pServerLevel.getBlockState(pPos.below()).is(Blocks.WATER) && pServerLevel.getBlockState(pPos.above()).is(Blocks.WATER);
    }
	
	//call in LivingEntity#hurt;
	public static void cancelWalkAnim(LivingEntity entity)
	{
    	if(entity.getDeltaMovement().horizontalDistanceSqr() <= 1.0E-6D)
    	{
    		entity.walkAnimation.setSpeed(0.0F);
    	}
	}
	
    //for idle & walk anim, WalkAnimationState#isMoving is inaccurate;
    public static boolean isMoving(Entity entity)
    {
    	return isMoving(entity, 2.5000003E-7F);
    }
	
    //copied from BodyRotationControl;
    public static boolean isMoving(Entity entity, double threshold)
    {
    	double x = entity.getX() - entity.xo;
    	double z = entity.getZ() - entity.zo;
    	return x * x + z * z > threshold;
    }
	
	public static boolean isDone(ServerPlayer player, String name)
	{
		Advancement advancement = player.server.getAdvancements().getAdvancement(ResourceLocation.parse(name));
		AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
		return progress.isDone();
	}
	
	public static void awardAdvancement(ServerPlayer player, String name)
	{
		Advancement advancement = player.server.getAdvancements().getAdvancement(ResourceLocation.parse(name));
		AdvancementProgress progress = player.getAdvancements().getOrStartProgress(advancement);
		if(!progress.isDone())
		{
			progress.getRemainingCriteria().forEach(t ->
			{
				player.getAdvancements().award(advancement, t);
			});
		}
	}
	
    public static void disableShield(LivingEntity entity, DamageSource source, int ticks)
    {
    	if(entity.isDamageSourceBlocked(source))
    	{
        	if(entity instanceof Player player)
        	{
        		player.disableShield(true);
        	}
        	else
        	{
        		entity.stopUsingItem();
        		entity.level.broadcastEntityEvent(entity, (byte) 30);
        	}
    	}
    }
	
    public static boolean isNight(LevelAccessor level)
    {
    	return level.dayTime() % 24000L >= 13000L;
    }
    
    //copied from Mob, cause private;
    public static float rotlerp(float pAngle, float pTargetAngle, float pMaxIncrease) 
    {
        float f = Mth.wrapDegrees(pTargetAngle - pAngle);
        if(f > pMaxIncrease)
        {
        	f = pMaxIncrease;
        }
        if(f < -pMaxIncrease) 
        {
        	f = -pMaxIncrease;
        }
        return pAngle + f;
    }
    
    public static float horizontalDistanceTo(Entity entity, Entity target)
    {
    	return horizontalDistanceTo(entity, target.getX(), target.getZ());
    }
    
    public static float verticalDistanceTo(Entity entity, Entity target)
    {
    	return verticalDistanceTo(entity, target.getY());
    }
    
	public static float horizontalDistanceTo(Entity entity, double x, double z)
	{
		double relX = entity.getX() - x;
		double relZ = entity.getZ() - z;
		return Mth.sqrt((float) (relX * relX + relZ * relZ));
	}
	
	public static float verticalDistanceTo(Entity entity, double y)
	{
		double rel = entity.getY() - y;
		return Mth.sqrt((float) (rel * rel));
	}
    
	public static float distanceTo(Entity entity, Vec3 pos)
	{
		double x = entity.getX() - pos.x;
		double y = entity.getY() - pos.y;
		double z = entity.getZ() - pos.z;
		return Mth.sqrt((float) (x * x + y * y + z * z));
	}
	
	public static Vec3 getRandomPosition(RandomSource random, Vec3 start, double range)
	{
		return getRandomPosition(random, start, range, range, range);
	}
	
	//copied from BaseSpawner;
	public static Vec3 getRandomPosition(RandomSource random, Vec3 start, double xRange, double yRange, double zRange)
	{
        double x = start.x + (random.nextDouble() - random.nextDouble()) * xRange + 0.5D;
        double y = start.y + (random.nextDouble() - random.nextDouble()) * yRange + 0.5D;
        double z = start.z + (random.nextDouble() - random.nextDouble()) * zRange + 0.5D;
        return new Vec3(x, y, z);
	}
	
	public static Vec3 getRandomPositionAABB(AABB box, RandomSource random, double radius) 
	{
		double x = Mth.lerp(random.nextDouble(), box.minX, box.maxX) + (random.nextDouble() - 0.5D) * radius;
		double y = Mth.lerp(random.nextDouble(), box.minY, box.maxY) + (random.nextDouble() - 0.5D) * radius;
		double z = Mth.lerp(random.nextDouble(), box.minZ, box.maxZ) + (random.nextDouble() - 0.5D) * radius;
		return new Vec3(x, y, z);
	}
	
	public static double percent(double baseValue, double percent)
	{
		return baseValue * percent / 100.0D;
	}
	
	public static boolean isModLoaded(String modid)
	{
		return ModList.get().isLoaded(modid);
	}
	
	//for dash like stuffs, need to call every tick;
	public static void lookAtDirection(Entity entity, Anchor anchor)
	{
		entity.lookAt(anchor, entity.position().add(entity.getDeltaMovement().scale(100.0F)));
	}
	
	public static void dashToward(Entity entity, double scale)
	{
		dashToward(entity, scale, 0);
	}
	
	public static void dashToward(Entity entity, double xz, double y)
	{
		dash(entity, entity.getYHeadRot(), 90.0D, xz, y);
	}
	
	public static void dashBackward(Entity entity, double scale)
	{
		dashBackward(entity, scale, 0);
	}
	
	public static void dashBackward(Entity entity, double xz, double y)
	{
		dash(entity, entity.getYHeadRot(), -90.0D, xz, y);
	}
	
	public static void dash(Entity entity, double yRot, double degrees, double xz, double y)
	{
		double x = Math.cos(Math.toRadians(yRot + degrees));
        double z = Math.sin(Math.toRadians(yRot + degrees));
        entity.push(xz * x, y, xz * z);
	}
	
	//copied from Entity#lookAt;
	public static Vec2 lookAt(Vec3 start, Vec3 end)
	{
		double x = end.x - start.x;
		double y = end.y - start.y;
		double z = end.z - start.z;
		double root = Math.sqrt(x * x + z * z);
		double xRot = Mth.wrapDegrees((-(Mth.atan2(y, root) * (180.0F / Math.PI))));
		double yRot = Mth.wrapDegrees((Mth.atan2(z, x) * (180.0F / Math.PI)) - 90.0F);
	    return new Vec2((float) xRot, (float) yRot);
	}

	//simplified version;
	public static Vec3 getViewVector(Vec3 start, float xRot, float yRot, double dist)
	{
		return getViewVector(start, xRot, yRot, 0.0F, 0.0F, dist);
	}

	public static Vec3 getViewVector(Vec3 start, float xRot, float yRot, double l, double u, double f)
	{
		Vec3 forward = calculateViewVector(xRot, yRot);
		Vec3 up = calculateViewVector(xRot - 90.0F, yRot);
	    Vec3 left = forward.cross(up).scale(-1.0D);
		
		Vec3 offset = forward.scale(f).add(up.scale(u)).add(left.scale(l));
		return start.add(offset);
	}
	
	//copied from Entity#calculateViewVector, cause protected;
	public static Vec3 calculateViewVector(float xRot, float yRot) 
	{
		float x = xRot * ((float) Math.PI / 180.0F);
		float y = -yRot * ((float) Math.PI / 180.0F);
		return new Vec3(Mth.sin(y) * Mth.cos(x), -Mth.sin(x), Mth.cos(y) * Mth.cos(x));
	}
	
	//for EntityDataSerializers;
	public static void writeVec3(FriendlyByteBuf buf, Vec3 vec3)
	{
		buf.writeDouble(vec3.x);
		buf.writeDouble(vec3.y);
		buf.writeDouble(vec3.z);
	}
	
	public static Vec3 readVec3(FriendlyByteBuf buf)
	{
		return new Vec3(buf.readDouble(), buf.readDouble(), buf.readDouble());
	}
}
