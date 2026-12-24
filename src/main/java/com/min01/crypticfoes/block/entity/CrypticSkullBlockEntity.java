package com.min01.crypticfoes.block.entity;

import com.min01.crypticfoes.sound.CrypticSounds;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.SkullBlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class CrypticSkullBlockEntity extends SkullBlockEntity
{
	public final AnimationState blinkAnimationState = new AnimationState();
	public int tickCount;
	
	public CrypticSkullBlockEntity(BlockPos pPos, BlockState pBlockState)
	{
		super(pPos, pBlockState);
	}

	public static void tick(Level level, BlockPos pos, BlockState state, CrypticSkullBlockEntity block)
	{
		block.tickCount++;
		block.blinkAnimationState.animateWhen(level.hasNeighborSignal(pos), block.tickCount);
	}
	
	@Override
	public ResourceLocation getNoteBlockSound()
	{
		return CrypticSounds.HOWLER_SLEEP.get().getLocation();
	}

	@Override
	public BlockEntityType<?> getType()
	{
		return CrypticBlockEntities.CRYPTIC_SKULL.get();
	}
}
