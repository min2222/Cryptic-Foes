package com.min01.crypticfoes.mixin;

import java.util.Optional;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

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
	@ModifyVariable(method = "useOn", at = @At("STORE"), ordinal = 3)
	private Optional<BlockState> crypticfoes$useOn(Optional<BlockState> original, UseOnContext pContext)
	{
		Level level = pContext.getLevel();
		BlockPos blockPos = pContext.getClickedPos();
		Player player = pContext.getPlayer();
		
		BlockState blockState = level.getBlockState(blockPos);
		Block block = blockState.getBlock();
	    
		if(CrypticUtil.isSilenced(level, block, blockPos))
		{
			CrypticUtil.unsilenceBlock(level, block, blockPos);
			level.playSound(player, blockPos, CrypticSounds.SILENCING_BLEND_OFF.get(), SoundSource.BLOCKS, 1.0F, 1.0F);
			level.levelEvent(player, 3004, blockPos, 0);
			return Optional.of(blockState);
		}
		
		return original;
	}
}
