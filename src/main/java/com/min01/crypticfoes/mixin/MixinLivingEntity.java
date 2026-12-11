package com.min01.crypticfoes.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;

import net.minecraft.world.entity.LivingEntity;

@Mixin(LivingEntity.class)
public class MixinLivingEntity
{
	@WrapMethod(method = "tickEffects")
	private void crypticfoes$addParticle(Operation<Void> original)
	{
		//TODO, custom particle logic for Stunned effect;
		original.call();
	}
}
