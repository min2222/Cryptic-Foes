package com.min01.crypticfoes.effect;

import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectCategory;

public class BaseMobEffect extends MobEffect
{
	public BaseMobEffect(MobEffectCategory pCategory, int pColor) 
	{
		super(pCategory, pColor);
	}

	@Override
	public boolean shouldApplyEffectTickThisTick(int duration, int amplifier)
	{
		return true;
	}
}
