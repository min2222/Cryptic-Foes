package com.min01.crypticfoes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.min01.crypticfoes.util.CrypticUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

@Mixin(Entity.class)
public class MixinEntity
{
	@WrapOperation(method = "checkFallDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;gameEvent(Lnet/minecraft/core/Holder;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V"))
	private void crypticfoes$checkFallDamage(Level instance, Holder<GameEvent> gameEvent, Vec3 pos, GameEvent.Context context, Operation<Void> original, double y, boolean onGround, BlockState state, BlockPos blockPos)
	{
		if(CrypticUtil.isSilenced(instance, state.getBlock(), blockPos))
		{
			return;
		}
		original.call(instance, gameEvent, pos, context);
	}
	
	@WrapMethod(method = "vibrationAndSoundEffectsFromBlock")
	private boolean crypticfoes$vibrationAndSoundEffectsFromBlock(BlockPos pos, BlockState state, boolean playStepSound, boolean broadcastGameEvent, Vec3 entityPos, Operation<Boolean> original)
	{
		Entity entity = (Entity) (Object) this;
		if(CrypticUtil.isSilenced(entity.level, state.getBlock(), pos))
		{
			return false;
		}
		return original.call(pos, state, playStepSound, broadcastGameEvent, entityPos);
	}
}
