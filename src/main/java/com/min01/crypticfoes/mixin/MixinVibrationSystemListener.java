package com.min01.crypticfoes.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.min01.crypticfoes.util.CrypticUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.Vec3;

@Mixin(VibrationSystem.Listener.class)
public class MixinVibrationSystemListener
{
	@WrapMethod(method = "handleGameEvent")
	private boolean crypticfoes$handleGameEvent(ServerLevel pLevel, GameEvent pGameEvent, GameEvent.Context pContext, Vec3 pPos, Operation<Boolean> original)
	{
		BlockPos pos = BlockPos.containing(pPos);
		BlockState state = pLevel.getBlockState(pos);
		if(pContext.sourceEntity() != null)
		{
			Entity entity = pContext.sourceEntity();
			pos = entity.getOnPos();
		}
		if(pContext.affectedState() != null)
		{
			state = pContext.affectedState();
		}
    	if(CrypticUtil.isSilenced(pLevel, state.getBlock(), pos))
    	{
    		return false;
    	}
		return original.call(pLevel, pGameEvent, pContext, pPos);
	}
}
