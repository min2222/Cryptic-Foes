package com.min01.crypticfoes.event;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.api.entity.CameraShakeEntity;
import com.min01.crypticfoes.effect.CrypticMobEffects;

import net.minecraft.client.Minecraft;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ComputeFovModifierEvent;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = CrypticFoes.MOD_ID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public class ClientEventHandlerForge
{
	@SubscribeEvent
	public static void onComputeFovModifier(ComputeFovModifierEvent event)
	{
		Minecraft minecraft = Minecraft.getInstance();
		if(minecraft.player.hasEffect(CrypticMobEffects.STUNNED.get()) && !minecraft.player.isSpectator())
		{
			event.setNewFovModifier(event.getFovModifier() - 0.5F);
		}
	}
	
    @SubscribeEvent
    public static void onComputeCameraAngles(ViewportEvent.ComputeCameraAngles event) 
    {
    	CameraShakeEntity.cameraShake(event);
    }
    
	@SubscribeEvent
	public static void onInteractionKeyMappingTriggered(InputEvent.InteractionKeyMappingTriggered event)
	{
		Minecraft minecraft = Minecraft.getInstance();
		if(minecraft.player.hasEffect(CrypticMobEffects.STUNNED.get()) && !minecraft.player.isSpectator())
		{
			event.setSwingHand(false);
			event.setCanceled(true);
		}
	}
}
