package com.min01.crypticfoes.entity.renderer;

import com.min01.crypticfoes.CrypticFoes;
import com.min01.crypticfoes.api.client.ModelPartPos;
import com.min01.crypticfoes.api.client.renderer.layer.GlowingLayer;
import com.min01.crypticfoes.entity.living.HowlerEntity;
import com.min01.crypticfoes.entity.model.HowlerModel;
import com.mojang.blaze3d.vertex.PoseStack;

import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider.Context;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class HowlerRenderer extends MobRenderer<HowlerEntity, HowlerModel>
{
	private static final ResourceLocation LAYER_LOCATION = CrypticFoes.location("textures/entity/howler_layer.png");

	public static final String[] HEAD = new String[] { "howlersleeppivot", "howler", "body", "body_no_hands", "head" };
	
	public HowlerRenderer(Context pContext)
	{
		super(pContext, new HowlerModel(pContext.bakeLayer(HowlerModel.LAYER_LOCATION)), 0.5F);
		this.addLayer(new GlowingLayer<>(this, LAYER_LOCATION));
	}
	
	@Override
	public void render(HowlerEntity pEntity, float pEntityYaw, float pPartialTicks, PoseStack pPoseStack, MultiBufferSource pBuffer, int pPackedLight)
	{
		super.render(pEntity, pEntityYaw, pPartialTicks, pPoseStack, pBuffer, pPackedLight);
		
		ModelPartPos modelPartPos = pEntity.getModelPartPos();
		modelPartPos.setPos(pEntity, this, this.model.root(), "head", HEAD, pPartialTicks);
	}
	
	@Override
	public ResourceLocation getTextureLocation(HowlerEntity pEntity) 
	{
		String variant  = "";
		if(pEntity.hasCustomName())
		{
			Component component = pEntity.getCustomName();
			String name = component.getString();
			if(name.equals("Sonar") || name.equals("Fruit"))
			{
				variant = "_" + name.toLowerCase();
			}
		}
		return CrypticFoes.location("textures/entity/howler" + variant + ".png");
	}
}
