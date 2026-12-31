package com.min01.crypticfoes.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.min01.crypticfoes.effect.CrypticMobEffects;
import com.min01.crypticfoes.particle.CrypticParticles;

import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.network.protocol.game.ClientboundUpdateMobEffectPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;

@Mixin(LivingEntity.class)
public class MixinLivingEntity
{
	@WrapOperation(method = "tickEffects", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;addParticle(Lnet/minecraft/core/particles/ParticleOptions;DDDDDD)V"))
	private void crypticfoes$tickEffects(Level instance, ParticleOptions pParticleData, double pX, double pY, double pZ, double pXSpeed, double pYSpeed, double pZSpeed, Operation<Void> original)
	{
		LivingEntity entity = (LivingEntity) (Object) this;
		if(entity.hasEffect(CrypticMobEffects.STUNNED.get()))
		{
			//might cause some performance issue, but not sure;
			if(entity.level instanceof ServerLevel serverLevel)
			{
		    	for(ServerPlayer player : serverLevel.players()) 
		    	{
					//manual send to client for particles;
			    	player.connection.send(new ClientboundUpdateMobEffectPacket(entity.getId(), entity.getEffect(CrypticMobEffects.STUNNED.get())));
		    	}
			}
			//custom spawning logic;
			if(entity.tickCount % 5 == 0)
			{
				original.call(instance, CrypticParticles.STUNNED.get(), entity.getRandomX(1.0F), entity.getEyeY(), entity.getRandomZ(1.0F), pXSpeed, pYSpeed, pZSpeed);
			}
			if(entity.getActiveEffects().size() == 1)
			{
				//if only stunned is applied, prevent normal particles being displayed;
				return;
			}
		}
		original.call(instance, pParticleData, pX, pY, pZ, pXSpeed, pYSpeed, pZSpeed);
	}
}
