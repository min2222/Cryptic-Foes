package com.min01.crypticfoes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.min01.crypticfoes.util.CrypticUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

@Mixin(Entity.class)
public class MixinEntity
{
	@WrapOperation(method = "checkFallDamage", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;gameEvent(Lnet/minecraft/world/level/gameevent/GameEvent;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/level/gameevent/GameEvent$Context;)V"))
	private void crypticfoes$checkFallDamage(Level instance, GameEvent pEvent, Vec3 pPosition, GameEvent.Context pContext, Operation<Void> original, double pY, boolean pOnGround, BlockState pState, BlockPos pPos)
	{
		if(CrypticUtil.isSilenced(instance, pState.getBlock(), pPos))
		{
			return;
		}
		original.call(instance, pEvent, pPosition, pContext);
	}
	
	@WrapMethod(method = "vibrationAndSoundEffectsFromBlock")
	private boolean crypticfoes$vibrationAndSoundEffectsFromBlock(BlockPos pPos, BlockState pState, boolean pPlayStepSound, boolean pBroadcastGameEvent, Vec3 pos, Operation<Boolean> original)
	{
		Entity entity = (Entity) (Object) this;
		if(CrypticUtil.isSilenced(entity.level, pState.getBlock(), pPos))
		{
			return false;
		}
		return original.call(pPos, pState, pPlayStepSound, pBroadcastGameEvent, pos);
	}
}
