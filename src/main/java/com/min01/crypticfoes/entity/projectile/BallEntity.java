package com.min01.crypticfoes.entity.projectile;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.projectile.ItemSupplier;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class BallEntity extends Projectile implements ItemSupplier
{
	public BallEntity(EntityType<? extends Projectile> pEntityType, Level pLevel)
	{
		super(pEntityType, pLevel);
	}

	@Override
	protected void defineSynchedData()
	{
		
	}

	@Override
	public ItemStack getItem()
	{
		return null;
	}
}
