package com.min01.crypticfoes.effect;

import com.min01.crypticfoes.CrypticFoes;

import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.effect.MobEffect;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CrypticMobEffects 
{
	public static final DeferredRegister<MobEffect> MOB_EFFECTS = DeferredRegister.create(BuiltInRegistries.MOB_EFFECT, CrypticFoes.MOD_ID);
	
	public static final Holder<MobEffect> STUNNED = MOB_EFFECTS.register("stunned", () -> new StunnedEffect());
}
