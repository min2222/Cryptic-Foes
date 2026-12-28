package com.min01.crypticfoes.mixin;

import org.spongepowered.asm.mixin.Mixin;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.min01.crypticfoes.util.CrypticUtil;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.vibrations.VibrationSystem;
import net.minecraft.world.phys.Vec3;

@Mixin(VibrationSystem.Listener.class)
public class MixinVibrationSystemListener
{
	@WrapMethod(method = "handleGameEvent")
	private boolean crypticfoes$handleGameEvent(ServerLevel level, Holder<GameEvent> gameEvent, GameEvent.Context context, Vec3 pos, Operation<Boolean> original)
	{
		BlockPos blockPos = BlockPos.containing(pos);
		BlockState state = level.getBlockState(blockPos);
		if(context.affectedState() != null)
		{
			state = context.affectedState();
		}
    	if(CrypticUtil.isSilenced(level, state.getBlock(), blockPos))
    	{
    		return false;
    	}
		return original.call(level, gameEvent, context, pos);
	}
}
