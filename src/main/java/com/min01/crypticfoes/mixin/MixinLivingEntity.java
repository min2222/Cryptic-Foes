package com.min01.crypticfoes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.min01.crypticfoes.particle.CrypticParticles;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

@Mixin(LivingEntity.class)
public class MixinLivingEntity
{
	@WrapOperation(method = "tickEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
	private void crypticfoes$tickEffects(Level instance, ParticleOptions particleData, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed, Operation<Void> original)
	{
		LivingEntity entity = (LivingEntity) (Object) this;
		if(particleData == CrypticParticles.STUNNED.get())
		{
			//custom spawning logic;
			if(entity.tickCount % 5 == 0)
			{
				original.call(instance, particleData, entity.getRandomX(1.0F), entity.getEyeY(), entity.getRandomZ(1.0F), xSpeed, ySpeed, zSpeed);
			}
			return;
		}
		original.call(instance, particleData, x, y, z, xSpeed, ySpeed, zSpeed);
	}
}
