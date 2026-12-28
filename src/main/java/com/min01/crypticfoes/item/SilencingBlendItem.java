package com.min01.crypticfoes.item;

import com.min01.crypticfoes.api.util.CommonUtil;
import com.min01.crypticfoes.particle.CrypticParticles;
import com.min01.crypticfoes.sound.CrypticSounds;
import com.min01.crypticfoes.util.CrypticUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ParticleUtils;
import net.minecraft.util.valueproviders.UniformInt;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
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
		Block block = blockState.getBlock();
		if(!CrypticUtil.isSilenced(level, block, blockPos))
		{
			if(!player.getAbilities().instabuild)
			{
				stack.shrink(1);
			}
			player.playSound(CrypticSounds.SILENCING_BLEND_ON.get());
			CrypticUtil.silenceBlock(level, block, blockPos);
            ParticleUtils.spawnParticlesOnBlockFaces(level, blockPos, CrypticParticles.SILENCING.get(), UniformInt.of(3, 5));
			if(player instanceof ServerPlayer serverPlayer)
			{
	            CommonUtil.awardAdvancement(serverPlayer, "crypticfoes:use_silencing_blend");
			}
			return InteractionResult.SUCCESS;
		}
		return super.useOn(pContext);
	}
}
