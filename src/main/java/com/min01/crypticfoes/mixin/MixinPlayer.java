package com.min01.crypticfoes.mixin;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.min01.crypticfoes.sound.CrypticSounds;
import com.min01.crypticfoes.tags.CrypticItemTags;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

@Mixin(Player.class)
public class MixinPlayer
{
	@WrapOperation(method = "eat", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/Level;playSound(Lnet/minecraft/world/entity/player/Player;DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FF)V"))
	private void crypticfoes$eat(Level instance, @Nullable Player player, double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch, Operation<Void> original, Level level, ItemStack food, FoodProperties foodProperties)
	{
		//replace SoundEvents.PLAYER_BURP;
		if(food.is(CrypticItemTags.BURP_FOODS))
		{
			sound = CrypticSounds.CAVE_SALAD_BURP.get();
		}
		original.call(instance, player, x, y, z, sound, category, volume, pitch);
	}
}
