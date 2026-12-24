package com.min01.crypticfoes.event;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.api.client.renderer.NoneRenderer;
import com.min01.crypticfoes.api.entity.CameraShakeEntity;
import com.min01.crypticfoes.block.CrypticSkullBlock.CrypticSkullTypes;
import com.min01.crypticfoes.block.entity.CrypticBlockEntities;
import com.min01.crypticfoes.block.entity.renderer.CrypticSkullRenderer;
import com.min01.crypticfoes.block.entity.renderer.ScreamerRenderer;
import com.min01.crypticfoes.block.model.HowlerHeadModel;
import com.min01.crypticfoes.block.model.ScreamerModel;
import com.min01.crypticfoes.effect.CrypticMobEffects;
import com.min01.crypticfoes.entity.CrypticEntities;
import com.min01.crypticfoes.entity.model.HowlerModel;
import com.min01.crypticfoes.entity.renderer.HowlerRenderer;
import com.min01.crypticfoes.entity.renderer.HowlerScreamRenderer;
import com.min01.crypticfoes.item.CrypticItems;
import com.min01.crypticfoes.item.component.CrypticDataComponentTypes;
import com.min01.crypticfoes.item.component.HornCharge;
import com.min01.crypticfoes.particle.CrypticParticles;
import com.min01.crypticfoes.particle.DustPillarParticle;
import com.min01.crypticfoes.particle.HowlerShockwaveParticle;
import com.min01.crypticfoes.particle.SilencingParticle;
import com.min01.crypticfoes.particle.StunnedParticle;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.Input;
import net.minecraft.client.renderer.blockentity.SkullBlockRenderer;
import net.minecraft.client.renderer.item.ItemProperties;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ComputeFovModifierEvent;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterEntitySpectatorShadersEvent;
import net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent;
import net.neoforged.neoforge.client.event.ViewportEvent;

@EventBusSubscriber(modid = CrypticFoes.MOD_ID, value = Dist.CLIENT)
public class ClientEventHandler 
{
	@SubscribeEvent
	public static void onFMLClientSetup(FMLClientSetupEvent event)
	{
		event.enqueueWork(() ->
		{
	        ItemProperties.register(CrypticItems.MONSTROUS_HORN.get(), ResourceLocation.parse("charge"), (stack, level, entity, seed) ->
	        {
	    		HornCharge hornCharge = stack.get(CrypticDataComponentTypes.HORN_CHARGE);
	    		int charge = Mth.floor(hornCharge.hornCharge() / 2);
	        	if(entity != null && entity.isUsingItem())
	        	{
	        		charge += 0.5F;
	        	}
	        	return charge;
	        });
	        SkullBlockRenderer.SKIN_BY_TYPE.put(CrypticSkullTypes.HOWLER, CrypticFoes.location("textures/entity/howler.png"));
		});
	}
	
	@SubscribeEvent
	public static void onRegisterEntitySpectatorShaders(RegisterEntitySpectatorShadersEvent event)
	{
		//event.register(CrypticEntities.HOWLER.get(), CrypticFoes.location("shaders/post/howler.json"));
	}
	
    @SubscribeEvent
    public static void onRegisterBlockEntityRenderers(EntityRenderersEvent.RegisterRenderers event)
    {
    	event.registerBlockEntityRenderer(CrypticBlockEntities.CRYPTIC_SKULL.get(), CrypticSkullRenderer::new);
    	event.registerBlockEntityRenderer(CrypticBlockEntities.SCREAMER.get(), ScreamerRenderer::new);
    }
    
	@SubscribeEvent
	public static void onRegisterEntityRenderers(EntityRenderersEvent.RegisterRenderers event)
	{
		event.registerEntityRenderer(CrypticEntities.CAMERA_SHAKE.get(), NoneRenderer::new);
		
		event.registerEntityRenderer(CrypticEntities.HOWLER.get(), HowlerRenderer::new);
		event.registerEntityRenderer(CrypticEntities.HOWLER_SCREAM.get(), HowlerScreamRenderer::new);
	}
	
	@SubscribeEvent
	public static void onCreateSkullModels(EntityRenderersEvent.CreateSkullModels event)
	{
		event.registerSkullModel(CrypticSkullTypes.HOWLER, new HowlerHeadModel(event.getEntityModelSet().bakeLayer(HowlerHeadModel.LAYER_LOCATION)));
	}
	
    @SubscribeEvent
    public static void onRegisterLayerDefinitions(EntityRenderersEvent.RegisterLayerDefinitions event)
    {
    	event.registerLayerDefinition(HowlerModel.LAYER_LOCATION, HowlerModel::createBodyLayer);
    	event.registerLayerDefinition(HowlerHeadModel.LAYER_LOCATION, HowlerHeadModel::createHeadModel);
    	event.registerLayerDefinition(ScreamerModel.LAYER_LOCATION, ScreamerModel::createBodyLayer);
    }
    
	@SubscribeEvent
	public static void onRegisterParticleProviders(RegisterParticleProvidersEvent event)
	{
		event.registerSpriteSet(CrypticParticles.SILENCING.get(), SilencingParticle.Provider::new);
		event.registerSpriteSet(CrypticParticles.HOWLER_SHOCKWAVE.get(), HowlerShockwaveParticle.Provider::new);
		event.registerSpecial(CrypticParticles.DUST_PILLAR.get(), new DustPillarParticle.Provider());
		event.registerSpriteSet(CrypticParticles.STUNNED.get(), StunnedParticle.Provider::new);
	}
	
	@SubscribeEvent
	public static void onComputeFovModifier(ComputeFovModifierEvent event)
	{
		Minecraft minecraft = Minecraft.getInstance();
		if(minecraft.player.hasEffect(CrypticMobEffects.STUNNED) && !minecraft.player.isSpectator())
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
	public static void onMovementInputUpdate(MovementInputUpdateEvent event)
	{
		Player player = event.getEntity();
		Input input = event.getInput();
		//prevent moving while stunned;
		if(player.hasEffect(CrypticMobEffects.STUNNED) && !player.isSpectator())
		{
			input.up = false;
			input.down = false;
			input.left = false;
			input.right = false;
			input.jumping = false;
			input.shiftKeyDown = false;
			input.forwardImpulse = 0.0F;
			input.leftImpulse = 0.0F;
		}
	}
    
	@SubscribeEvent
	public static void onInteractionKeyMappingTriggered(InputEvent.InteractionKeyMappingTriggered event)
	{
		Minecraft minecraft = Minecraft.getInstance();
		if(minecraft.player.hasEffect(CrypticMobEffects.STUNNED) && !minecraft.player.isSpectator())
		{
			event.setSwingHand(false);
			event.setCanceled(true);
		}
	}
}
