package com.min01.crypticfoes.item;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class SilencingBlendItem extends Item
{
	public SilencingBlendItem(Item.Properties pProperties)
	{
		super(pProperties);
	}

	@Override
	public InteractionResult useOn(UseOnContext pContext)
	{
		Level level = pContext.getLevel();
		Player player = pContext.getPlayer();
		ItemStack stack = pContext.getItemInHand();
		BlockPos blockPos = pContext.getClickedPos();
		BlockState blockState = level.getBlockState(blockPos);
		//TODO silencing block;
		return super.useOn(pContext);
	}
}
