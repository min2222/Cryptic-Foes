package com.min01.crypticfoes.mixin;

import java.util.Optional;

import javax.annotation.Nullable;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.min01.crypticfoes.sound.CrypticSounds;
import com.min01.crypticfoes.util.CrypticUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(AxeItem.class)
public class MixinAxeItem
{
	@ModifyReturnValue(method = "evaluateNewBlockState", at = @At("RETURN"))
	private Optional<BlockState> crypticfoes$evaluateNewBlockState(Optional<BlockState> original, Level level, BlockPos pos, @Nullable Player player, BlockState state, UseOnContext context)
	{
		Block block = state.getBlock();
		if(CrypticUtil.isSilenced(level, block, pos))
		{
			CrypticUtil.unsilenceBlock(level, block, pos);
			level.playSound(player, pos, CrypticSounds.SILENCING_BLEND_OFF.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
			level.levelEvent(player, 3004, pos, 0);
			return Optional.of(state);
		}
		return original;
	}
}
