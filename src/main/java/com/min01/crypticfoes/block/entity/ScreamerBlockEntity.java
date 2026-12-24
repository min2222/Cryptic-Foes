package com.min01.crypticfoes.block.entity;

import com.min01.crypticfoes.block.ScreamerBlock;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.AnimationState;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;

public class ScreamerBlockEntity extends BlockEntity
{
	public final AnimationState screamAnimationState = new AnimationState();
	public int tickCount;
	
	public ScreamerBlockEntity(BlockPos pPos, BlockState pBlockState) 
	{
		super(CrypticBlockEntities.SCREAMER.get(), pPos, pBlockState);
	}
	
	public static void tick(Level level, BlockPos pos, BlockState state, ScreamerBlockEntity block)
	{
		block.tickCount++;
		block.screamAnimationState.animateWhen(state.getValue(ScreamerBlock.ACTIVATED), block.tickCount);
	}
}
